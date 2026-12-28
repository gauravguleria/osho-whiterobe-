package in.whiterobe.meditation;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Predicate;

final class FolderSelection<Folder, Key> {
    private final List<Folder> path = new ArrayList<>();
    private final LinkedHashSet<Key> checked = new LinkedHashSet<>();

    FolderSelection(Folder root) { path.add(root); }

    Folder current() { return path.get(path.size() - 1); }
    boolean atRoot() { return path.size() == 1; }
    void enter(Folder child) { path.add(child); }
    boolean hasAncestor(Predicate<Folder> predicate) { return path.stream().anyMatch(predicate); }

    boolean back() {
        if (atRoot()) return false;
        path.remove(path.size() - 1);
        return true;
    }

    void toggle(Key key) { if (!checked.remove(key)) checked.add(key); }
    boolean contains(Key key) { return checked.contains(key); }
    int size() { return checked.size(); }
    List<Key> commit() { return new ArrayList<>(checked); }
    void cancel() { checked.clear(); }
}
