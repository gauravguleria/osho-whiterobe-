package in.whiterobe.meditation;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.database.Cursor;
import android.net.Uri;
import android.os.CancellationSignal;
import android.provider.DocumentsContract;
import android.provider.DocumentsContract.Document;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** Browses only directories below an Android document-tree grant. */
final class AudioFolderBrowser {
    private final Activity activity;
    private final Uri tree;
    private final Function<String, String> translate;
    private final Consumer<List<Uri>> onSelected;
    private final FolderSelection<Folder, Uri> selection;

    private static final class Folder {
        final Uri uri;
        final String name;

        Folder(Uri uri, String name) {
            this.uri = uri;
            this.name = name;
        }
    }

    static String documentId(Uri folder) {
        List<String> path = folder.getPathSegments();
        if (path.size() == 2 && "tree".equals(path.get(0))) {
            return DocumentsContract.getTreeDocumentId(folder);
        }
        if (path.size() == 4 && "tree".equals(path.get(0)) && "document".equals(path.get(2))) {
            return DocumentsContract.getDocumentId(folder);
        }
        throw new IllegalArgumentException("Expected a granted tree or a document inside it");
    }

    static Uri document(Uri folder) {
        return DocumentsContract.buildDocumentUriUsingTree(folder, documentId(folder));
    }

    AudioFolderBrowser(Activity activity, Uri tree, Function<String, String> translate,
                       Consumer<List<Uri>> onSelected) {
        this.activity = activity;
        this.tree = tree;
        this.translate = translate;
        this.onSelected = onSelected;
        selection = new FolderSelection<>(new Folder(tree, translate.apply("Selected folder")));
    }

    void show() {
        load();
    }

    private void load() {
        Folder current = selection.current();
        CancellationSignal cancellation = new CancellationSignal();
        ProgressDialog progress = new ProgressDialog(activity);
        progress.setMessage(translate.apply("Checking folder…"));
        progress.setCanceledOnTouchOutside(false);
        progress.setOnCancelListener(dialog -> {
            cancellation.cancel();
            selection.cancel();
        });
        progress.show();
        new Thread(() -> {
            try {
                List<Folder> children = children(current, cancellation);
                activity.runOnUiThread(() -> {
                    if (activity.isDestroyed() || activity.isFinishing() || cancellation.isCanceled()) return;
                    progress.dismiss();
                    render(current, children);
                });
            } catch (Exception e) {
                activity.runOnUiThread(() -> {
                    if (activity.isDestroyed() || activity.isFinishing() || cancellation.isCanceled()) return;
                    progress.dismiss();
                    new AlertDialog.Builder(activity)
                            .setMessage(translate.apply("Folder unreadable. Choose it again."))
                            .setPositiveButton(translate.apply("OK"), (dialog, which) -> back())
                            .show();
                });
            }
        }, "audio-folder-browser").start();
    }

    private List<Folder> children(Folder folder, CancellationSignal cancellation) throws IOException {
        List<Folder> result = new ArrayList<>();
        Uri uri = DocumentsContract.buildChildDocumentsUriUsingTree(tree, documentId(folder.uri));
        String[] projection = {Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE};
        try (Cursor cursor = activity.getContentResolver().query(uri, projection, null, null, null, cancellation)) {
            if (cursor == null) throw new IOException("Folder unavailable");
            while (cursor.moveToNext()) {
                cancellation.throwIfCanceled();
                if (!Document.MIME_TYPE_DIR.equals(cursor.getString(2))) continue;
                String id = cursor.getString(0);
                String name = cursor.getString(1);
                if (id == null || name == null || selection.hasAncestor(parent -> documentId(parent.uri).equals(id))) continue;
                result.add(new Folder(DocumentsContract.buildDocumentUriUsingTree(tree, id), name));
            }
        }
        result.sort((first, second) -> Rotation.compareNames(first.name, second.name));
        return result;
    }

    private void render(Folder folder, List<Folder> children) {
        List<String> labels = new ArrayList<>();
        labels.add(translate.apply(selection.contains(folder.uri) ? "Remove this folder from selection" : "Select this folder"));
        for (Folder child : children) labels.add(child.name + (selection.contains(child.uri) ? " ✓" : ""));

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(folder.name + " · " + selection.size() + " " + translate.apply("Selected folders"))
                .setItems(labels.toArray(new String[0]), (ignored, item) -> {
                    if (item == 0) {
                        selection.toggle(folder.uri);
                        render(folder, children);
                    } else {
                        selection.enter(children.get(item - 1));
                        load();
                    }
                })
                .setNegativeButton(translate.apply("Cancel"), (ignored, which) -> selection.cancel())
                .setPositiveButton(translate.apply("Add selected folders"), (ignored, which) ->
                        onSelected.accept(selection.commit()))
                .create();
        if (!selection.atRoot()) dialog.setButton(AlertDialog.BUTTON_NEUTRAL, translate.apply("Back"), (ignored, which) -> back());
        dialog.setCanceledOnTouchOutside(false);
        dialog.setOnCancelListener(ignored -> back());
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(selection.size() > 0);
    }

    private void back() {
        if (selection.back()) load();
        else selection.cancel();
    }
}
