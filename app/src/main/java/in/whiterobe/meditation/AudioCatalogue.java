package in.whiterobe.meditation;

import android.app.Activity;
import android.app.AlertDialog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Function;

final class AudioCatalogue {
    private static final String[][][] MUSIC = {
        {{"Miscellaneous", "Oshoba – Zen Anecdotes in Sound · 12", "Endless Skies · 11",
                "Laughing Drums · 6", "Ocean of Bliss · 4", "Buddhas Enjoying Freedom · 14",
                "Gurdjieff's Sacred Dances · 16"},
         {"Evening Satsang", "Oshoba Music", "Evening Satsang 4", "Evening Satsang 5",
                "Evening Satsang 6", "Evening Satsang 7", "Evening Satsang 8", "Evening Satsang 9", "Hari Bol"}},
        {{"Sannyas Celebration Music", "Sannyas Celebration 1 · 6", "Sannyas Celebration 1998-05-08 · 8",
                "Sannyas Celebration 2 · 4"},
         {"Keertan", "Mata ji's Keertan · 7", "Osho Keertan 1988 · 8", "Osho Keertan 1990 · 4",
                "Keertan Taru Ma · 9"}}
    };

    private static final String[][] DISCOURSES = {
        {"English", "A Bird on the Wing · 11", "A Sudden Clash of Thunder · 10",
                "Ah This · 8", "Ancient Music In The Pines · 9"},
        {"Hindi", "Adhyatam Upanishad · 17", "Agyat Ki Aur · 7", "Amrit Dwar · 6", "Amrit Ki Disha · 8"}
    };

    private final Activity activity;
    private final Function<String, String> translate;
    private final Runnable saved;
    private final Runnable addFolders;
    private final Runnable saveOffline;
    private final String[][] groups;
    private final LinkedHashSet<String> selected = new LinkedHashSet<>();

    AudioCatalogue(Activity activity, int stage, Function<String, String> translate, Runnable saved, Runnable addFolders, Runnable saveOffline) {
        this.activity = activity;
        this.translate = translate;
        this.saved = saved;
        this.addFolders = addFolders;
        this.saveOffline = saveOffline;
        groups = stage == 2 ? DISCOURSES : MUSIC[stage];
    }

    void show() {
        String[] categories = new String[groups.length + (saveOffline == null ? 2 : 3)];
        categories[0] = translate.apply("Saved offline collections");
        categories[1] = translate.apply("All collections");
        for (int i = 0; i < groups.length; i++) categories[i + 2] = translate.apply(groups[i][0]);
        if (saveOffline != null) categories[categories.length - 1] = translate.apply("Save a local folder offline");
        new AlertDialog.Builder(activity).setTitle(translate.apply("Browse catalogue"))
                .setItems(categories, (dialog, which) -> {
                    if (which == 0) saved.run();
                    else if (saveOffline != null && which == categories.length - 1) saveOffline.run();
                    else entries(which == 1 ? -1 : which - 2);
                }).setNegativeButton(translate.apply("Close"), null).show();
    }

    private void entries(int group) {
        List<String> entries = new ArrayList<>();
        if (group < 0) {
            for (String[] g : groups) entries.addAll(Arrays.asList(g).subList(1, g.length));
        } else {
            entries.addAll(Arrays.asList(groups[group]).subList(1, groups[group].length));
        }
        boolean[] checked = new boolean[entries.size()];
        for (int i = 0; i < entries.size(); i++) checked[i] = selected.contains(entries.get(i));
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(translate.apply(group < 0 ? "All collections" : groups[group][0]))
                .setMultiChoiceItems(entries.toArray(new String[0]), checked, (ignored, which, on) -> {
                    if (on) selected.add(entries.get(which));
                    else selected.remove(entries.get(which));
                })
                .setNegativeButton(translate.apply("Close"), null)
                .setNeutralButton(translate.apply("Back"), (ignored, which) -> show())
                .setPositiveButton(translate.apply("Selected collections"), (ignored, which) -> summary(group))
                .create();
        dialog.setOnCancelListener(ignored -> show());
        dialog.show();
    }

    private void summary(int group) {
        String message = translate.apply("OshoWorld catalogue preview. Add audio files you can access on this device.");
        if (!selected.isEmpty()) message += "\n\n" + String.join("\n", selected);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(translate.apply("Selected collections")).setMessage(message)
                .setNegativeButton(translate.apply("Close"), null)
                .setNeutralButton(translate.apply("Back"), (ignored, which) -> entries(group))
                .setPositiveButton(translate.apply("Add folder"), (ignored, which) -> addFolders.run())
                .create();
        dialog.setOnCancelListener(ignored -> entries(group));
        dialog.show();
    }
}
