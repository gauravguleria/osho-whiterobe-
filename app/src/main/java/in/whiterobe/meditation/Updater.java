package in.whiterobe.meditation;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

final class Updater {
    static final String REPO = "gauravguleria/osho-whiterobe-";
    static final String RELEASE = "https://github.com/" + REPO + "/releases";
    private static final String LATEST_RELEASE = RELEASE + "/latest";
    private static final String RELEASE_API = "https://api.github.com/repos/" + REPO + "/releases/latest";
    private static final int MAX_RESPONSE_BYTES = 2 * 1024 * 1024;
    private final Activity activity;
    private final Store store;
    private boolean busy;

    Updater(Activity activity, Store store) {
        this.activity = activity;
        this.store = store;
        removeCachedInstaller("white-robe-update.apk");
        removeCachedInstaller("update-download.apk");
    }

    private void removeCachedInstaller(String name) {
        File file = new File(activity.getCacheDir(), name);
        if (file.isFile() && !file.delete()) {
            store.log("WARN", "Could not remove a cached installer");
        }
    }

    void check(boolean automatic) {
        if (busy) return;
        if (activity.getPackageName().endsWith(".debug")) {
            if (!automatic) show("Update checks", "Official releases are available on GitHub.");
            return;
        }
        if (PlaybackService.active) {
            if (!automatic) show("Meditation in progress", "Check for updates after the session.");
            return;
        }

        busy = true;
        if (!automatic) {
            Toast.makeText(activity, tr("Checking official releases…"), Toast.LENGTH_SHORT).show();
        }
        new Thread(() -> checkRelease(automatic), "update-check").start();
    }

    private void checkRelease(boolean automatic) {
        try {
            String current = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
            JSONObject release = readRelease();
            String tag = release.optString("tag_name");
            if (release.optBoolean("draft") || release.optBoolean("prerelease")
                    || !tag.matches("v[0-9]+[.][0-9]+[.][0-9]+")) {
                throw new IOException("Invalid stable release");
            }
            if (Rotation.compareVersions(tag, current) <= 0) {
                finishCheck(() -> {
                    if (!automatic) show("Up to date", tr("Installed version") + " " + current);
                });
                return;
            }
            store.log("INFO", "New stable release available");
            finishCheck(() -> new AlertDialog.Builder(activity)
                    .setTitle(tr("Update available") + " · " + tag)
                    .setMessage(tr("View the signed update on the official GitHub release page."))
                    .setNegativeButton(tr("Later"), null)
                    .setPositiveButton(tr("View release"), (dialog, which) -> openLatestRelease())
                    .show());
        } catch (FileNotFoundException e) {
            store.log("INFO", "No published stable release");
            finishCheck(() -> {
                if (!automatic) show("No release yet", "The next signed GitHub release will appear here.");
            });
        } catch (Exception e) {
            store.log("ERROR", "Update check failed: " + e.getClass().getSimpleName());
            finishCheck(() -> {
                if (!automatic) show("Update check failed", "Check the internet and official releases. See Diagnostics for details.");
            });
        }
    }

    private void openLatestRelease() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(LATEST_RELEASE))
                .addCategory(Intent.CATEGORY_BROWSABLE);
        try {
            activity.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            show("Update checks", "Open the official GitHub release page in a browser.");
        }
    }

    private void finishCheck(Runnable result) {
        activity.runOnUiThread(() -> {
            busy = false;
            if (!activity.isFinishing() && !activity.isDestroyed()) result.run();
        });
    }

    private String tr(String text) {
        return UiText.tr(store.prefs.getString("language", "en"), text);
    }

    private void show(String title, String message) {
        new AlertDialog.Builder(activity)
                .setTitle(tr(title))
                .setMessage(tr(message))
                .setPositiveButton(tr("OK"), null)
                .show();
    }

    private static JSONObject readRelease() throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(RELEASE_API).openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        connection.setRequestProperty("User-Agent", "WhiteRobe-Android");
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        try {
            int code = connection.getResponseCode();
            if (code == 404) throw new FileNotFoundException();
            if (code != 200) throw new IOException("Unexpected release response");
            try (InputStream in = connection.getInputStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                for (int bytesRead; (bytesRead = in.read(buffer)) != -1;) {
                    if (out.size() + bytesRead > MAX_RESPONSE_BYTES) throw new IOException("Release response too large");
                    out.write(buffer, 0, bytesRead);
                }
                return new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8));
            }
        } finally {
            connection.disconnect();
        }
    }
}
