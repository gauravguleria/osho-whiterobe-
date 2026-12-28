package in.whiterobe.meditation;

import android.app.Activity;
import android.app.AlertDialog;

import java.util.ArrayList;
import java.util.Arrays;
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
    private final String[][] groups;

    AudioCatalogue(Activity activity, int stage, Function<String, String> translate) {
        this.activity = activity;
        this.translate = translate;
        groups = stage == 2 ? DISCOURSES : MUSIC[stage];
    }

    void show() {
        String[] categories = new String[groups.length + 1];
        categories[0] = translate.apply("All collections");
        for (int i = 0; i < groups.length; i++) categories[i + 1] = translate.apply(groups[i][0]);
        new AlertDialog.Builder(activity).setTitle(translate.apply("Browse catalogue"))
                .setItems(categories, (dialog, which) -> entries(which - 1))
                .setNegativeButton(translate.apply("Close"), null).show();
    }

    private void entries(int group) {
        List<String> lines = new ArrayList<>();
        lines.add(translate.apply("Selected listings from OshoWorld. Download availability has not been verified."));
        for (int i = 0; i < groups.length; i++) {
            if (group >= 0 && i != group) continue;
            lines.add("");
            if (group < 0) lines.add(translate.apply(groups[i][0]));
            lines.addAll(Arrays.asList(groups[i]).subList(1, groups[i].length));
        }
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(translate.apply(group < 0 ? "All collections" : groups[group][0]))
                .setMessage(String.join("\n", lines))
                .setNegativeButton(translate.apply("Close"), null)
                .setNeutralButton(translate.apply("Back"), (ignored, which) -> show())
                .create();
        dialog.setOnCancelListener(ignored -> show());
        dialog.show();
    }
}
