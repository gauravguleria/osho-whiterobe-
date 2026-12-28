package in.whiterobe.meditation;

import java.util.Arrays;

public final class FolderSelectionTest {
    public static void main(String[] args) {
        FolderSelection<String, String> selection = new FolderSelection<>("root");
        selection.enter("gathering");
        selection.toggle("gathering");
        selection.enter("first set");
        selection.toggle("first set");
        if (!selection.back() || !selection.current().equals("gathering")) {
            throw new AssertionError("Back must return to the parent");
        }
        if (!selection.back() || selection.back() || !selection.atRoot()) {
            throw new AssertionError("Back at the root must exit");
        }
        selection.enter("celebration");
        selection.toggle("celebration");
        selection.toggle("gathering");
        if (!selection.commit().equals(Arrays.asList("first set", "celebration"))) {
            throw new AssertionError("Commit must keep selections from multiple folders in selection order");
        }
        selection.cancel();
        if (selection.size() != 0 || !selection.commit().isEmpty()) {
            throw new AssertionError("Cancel must discard all pending folders");
        }
        System.out.println("4 folder selection and navigation checks passed.");
    }
}
