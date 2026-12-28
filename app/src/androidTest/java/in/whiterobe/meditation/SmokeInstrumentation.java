package in.whiterobe.meditation;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityNodeInfo;

/** Device smoke runner: query live accessibility nodes without waiting for UI idle. */
public final class SmokeInstrumentation extends Instrumentation {
    private String phase;
    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        phase = args.getString("phase", "initial");
        start();
    }
    private AccessibilityNodeInfo search(AccessibilityNodeInfo node, String label, boolean prefix, boolean click) {
        if (node == null) return null;
        CharSequence value = node.getText();
        if (value != null && node.isEnabled() && node.isVisibleToUser()
                && (prefix ? value.toString().startsWith(label) : label.equalsIgnoreCase(value.toString()))
                && (!click || node.isClickable())) return node;
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo found = search(node.getChild(i), label, prefix, click);
            if (found != null) return found;
        }
        return null;
    }
    private void await(String label, boolean prefix, boolean click) {
        long deadline = SystemClock.elapsedRealtime() + 35000;
        while (SystemClock.elapsedRealtime() < deadline) {
            AccessibilityNodeInfo root = getUiAutomation().getRootInActiveWindow();
            AccessibilityNodeInfo node = search(root, label, prefix, click);
            if (node != null && (!click || node.performAction(AccessibilityNodeInfo.ACTION_CLICK))) {
                if (click) SystemClock.sleep(400);
                return;
            }
            SystemClock.sleep(250);
        }
        throw new AssertionError("Missing live UI node: " + label);
    }
    private void tap(String label) { await(label, false, true); }
    private void find(String label) { await(label, false, false); }
    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            getUiAutomation();
            Intent launch = new Intent(getTargetContext(), MainActivity.class);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getTargetContext().startActivity(launch);
            if ("initial".equals(phase)) {
                tap("Skip setup"); tap("Discourses"); find("No discourse series yet");
                verifyDiscourseImportFixture();
                tap("Browse catalogue"); find("OshoWorld spoken discourses"); tap("Close");
                tap("Saved offline series");
                // Dialog rows can expose text on a non-clickable child; use its parent.
                tapDialog("Smoke series");
                find("0 / 2 Completed"); tap("Play"); find("Pause"); find("Playing");
                SystemClock.sleep(2000); tap("Pause"); find("Resume"); tap("Stop"); find("Resume");
            } else if ("resume".equals(phase)) {
                tap("Discourses"); find("Smoke series"); tap("Resume"); find("Pause"); find("Playing");
                SystemClock.sleep(2000); tap("Stop"); find("Resume");
            } else throw new AssertionError("Unknown phase: " + phase);
            result.putString("stream", "\nSMOKE_PHASE_PASSED " + phase + "\n");
            finish(Activity.RESULT_OK, result);
        } catch (Throwable error) {
            result.putString("stream", "\n" + android.util.Log.getStackTraceString(error));
            finish(Activity.RESULT_CANCELED, result);
        }
    }

    private void verifyDiscourseImportFixture() throws Exception {
        String relative = "/wp-content/uploads/newAudios/Synthetic_series/silence.mp3";
        OshoWorldDiscourse client = new OshoWorldDiscourse((path, request) -> {
            if ("/api/server/audio/search-series-home".equals(path) && request != null
                    && "english".equals(request.getString("language"))) {
                return "{\"items\":[{\"slug\":\"synthetic-series\",\"title\":\"Fixture discourse\"}],\"total\":[{\"total\":1}]}";
            }
            if ("/synthetic-series".equals(path) && request == null) {
                return "<script id=\"__NEXT_DATA__\" type=\"application/json\">"
                        + "{\"props\":{\"pageProps\":{\"data\":{\"pageData\":{"
                        + "\"categoryData\":{\"slug\":\"synthetic-series\",\"_id\":\"sample\",\"language\":\"english\",\"category_type\":\"series\"},"
                        + "\"pageType\":\"audio\",\"total\":1,\"listData\":[{\"title\":\"Silent fixture\",\"duration\":\"00:00:01\",\"file\":\""
                        + relative + "\"}]}}}}}</script>";
            }
            throw new AssertionError("Unexpected metadata request: " + path);
        });
        OshoWorldDiscourse.Series series = client.series("english",1).items.get(0);
        OshoWorldDiscourse.Detail detail = client.detail(series);
        java.util.List<OshoWorldDiscourse.Episode> episodes = client.episodes(detail,1).items;
        if (episodes.size()!=1 || !relative.equals(episodes.get(0).path)) throw new AssertionError("Fixture metadata failed");
        for (String invalid : new String[]{
                "/wp-content/uploads/music/Album/song.mp3",
                "https://example.com/wp-content/uploads/newAudios/Series/voice.mp3",
                "/wp-content/uploads/newAudios/Series/%2e%2e/voice.mp3"}) {
            try {
                OshoWorldDiscourse.mediaUri(invalid);
                throw new AssertionError("Unexpected accepted media path");
            } catch (java.io.IOException expected) {}
        }
        try (java.io.InputStream incomplete = OshoWorldDiscourse.checkedAudio(
                new java.io.ByteArrayInputStream(new byte[]{1}),2,()->{})) {
            incomplete.read();
            incomplete.read();
            throw new AssertionError("Unexpected accepted truncated audio");
        } catch (java.io.IOException expected) {}
        java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.atomic.AtomicReference<String> failure = new java.util.concurrent.atomic.AtomicReference<>();
        java.util.concurrent.atomic.AtomicReference<android.net.Uri> saved = new java.util.concurrent.atomic.AtomicReference<>();
        int samples=8000, size=samples*2;
        java.nio.ByteBuffer wav=java.nio.ByteBuffer.allocate(44+size).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        wav.putInt(0x46464952).putInt(36+size).putInt(0x45564157).putInt(0x20746d66).putInt(16)
                .putShort((short)1).putShort((short)1).putInt(8000).putInt(16000)
                .putShort((short)2).putShort((short)16).putInt(0x61746164).putInt(size);
        OfflineCollections.startDiscourse(getTargetContext(),series.title,episodes,new OfflineCollections.Listener(){
            @Override public void onProgress(OfflineCollections.Progress progress) {}
            @Override public void onComplete(android.net.Uri uri,int files,int duplicates){saved.set(uri);done.countDown();}
            @Override public void onError(String message){failure.set(message);done.countDown();}
            @Override public void onCancelled(){failure.set("Fixture import was cancelled");done.countDown();}
        },path -> {
            if (!relative.equals(path)) throw new AssertionError("Unexpected fixture media request");
            return OshoWorldDiscourse.checkedAudio(new java.io.ByteArrayInputStream(wav.array()),wav.capacity(),()->{});
        });
        if (!done.await(10,java.util.concurrent.TimeUnit.SECONDS)) throw new AssertionError("Fixture import timed out");
        if (failure.get()!=null) throw new AssertionError(failure.get());
        java.util.List<Store.Track> tracks=new Store(getTargetContext()).tracks(saved.get().toString());
        if (tracks.size()!=1 || !tracks.get(0).name.equals("Silent fixture")) throw new AssertionError("Fixture is not in shared storage");
        if (OfflineCollections.list(getTargetContext(),"discourses").stream().noneMatch(item->
                item.treeUri.equals(saved.get()) && item.source.equals(OshoWorldDiscourse.ATTRIBUTION)))
            throw new AssertionError("Missing discourse source attribution");
    }
    private void tapDialog(String label) {
        long deadline = SystemClock.elapsedRealtime() + 35000;
        while (SystemClock.elapsedRealtime() < deadline) {
            AccessibilityNodeInfo node = search(getUiAutomation().getRootInActiveWindow(), label, true, false);
            while (node != null) {
                if (node.isClickable() && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                    SystemClock.sleep(400); return;
                }
                node = node.getParent();
            }
            SystemClock.sleep(250);
        }
        throw new AssertionError("Missing dialog row: " + label);
    }
}
