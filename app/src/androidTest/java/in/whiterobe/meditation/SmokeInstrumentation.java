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
                tap("Browse catalogue"); tap("All collections"); await("Selected listings from OshoWorld.", true, false); tap("Close");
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
