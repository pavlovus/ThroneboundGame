package com.mygdx.darkknight;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;

/**
 * Збереження після перемоги над босом. Лежить у ~/.prefs/thronebound, тож переживає вихід з гри.
 * Зброя і зілля записані номерами скринь, з яких їх узято: вміст скринь завжди однаковий.
 */
public class Checkpoint {
    private static final String PREFERENCES = "thronebound";
    private static final String KEY = "checkpoint";
    private static final String SUSPENDED_KEY = "suspended";

    /** Проходження, якому належить збереження. */
    public long run;
    /** Не чекпоінт після боса, а місце, де гравець вийшов з гри. Діє, доки герой живий. */
    public boolean suspended;
    public int health, armor;
    /** Чекпоінт, на який поверне смерть; лише для suspended, null - ще жодного боса не переможено. */
    public Checkpoint respawn;

    public float heroX, heroY;
    public int maxArmor;
    public int selectedWeapon;
    public boolean[] completedLevels;
    public boolean[] openedChests;
    public boolean[] emptiedChests;
    public boolean[] talkedCharacters;
    /** Скрині, зброя з яких у героя (в порядку клавіш 2, 3, ...). Меч є завжди. */
    public int[] weaponChests;
    /** Скрині, зілля з яких ще не випите. */
    public int[] spellChests;

    public void save() {
        write(KEY, this);
        clearSuspended();
    }

    /** Запам'ятовує місце виходу з гри. Нова гра не витісняє старої, доки в ній не пройдено жодної кімнати. */
    public void saveSuspended() {
        if (!hasCompletedLevel()) {
            Checkpoint previous = loadLatest();
            if (previous != null && previous.run != run) return;
        }
        write(SUSPENDED_KEY, this);
    }

    public static void clearSuspended() {
        write(SUSPENDED_KEY, null);
    }

    private static void write(String key, Checkpoint checkpoint) {
        try {
            Preferences preferences = Gdx.app.getPreferences(PREFERENCES);
            if (checkpoint == null) {
                if (!preferences.contains(key)) return;
                preferences.remove(key);
            } else {
                preferences.putString(key, new Json().toJson(checkpoint));
            }
            preferences.flush();
        } catch (RuntimeException e) {
            // Немає прав чи місця на диску - не привід ламати гру: до виходу чекпоінт працює з пам'яті
            Gdx.app.error("Checkpoint", "Не вдалося зберегти чекпоінт", e);
        }
    }

    /** @return місце, де вийшли з гри, інакше останній чекпоінт, інакше null */
    public static Checkpoint loadLatest() {
        Checkpoint left = read(SUSPENDED_KEY);
        return left != null && left.suspended && left.health > 0 ? left : load();
    }

    /** @return останній чекпоінт або null, якщо його немає чи файл пошкоджено */
    public static Checkpoint load() {
        return read(KEY);
    }

    private static Checkpoint read(String key) {
        try {
            String json = Gdx.app.getPreferences(PREFERENCES).getString(key, "");
            if (json.isEmpty()) return null;
            Checkpoint checkpoint = new Json().fromJson(Checkpoint.class, json);
            return checkpoint != null && checkpoint.isComplete() ? checkpoint : null;
        } catch (RuntimeException e) {
            Gdx.app.error("Checkpoint", "Збереження пошкоджене, ігнорую його", e);
            return null;
        }
    }

    private boolean hasCompletedLevel() {
        for (boolean completed : completedLevels) if (completed) return true;
        return false;
    }

    private boolean isComplete() {
        return completedLevels != null && openedChests != null && emptiedChests != null
            && talkedCharacters != null && weaponChests != null && spellChests != null && maxArmor > 0
            && (respawn == null || respawn.isComplete());
    }

    /** Чи підходить збереження до поточного вмісту гри (кількості кімнат, скринь і персонажів). */
    public boolean matches(int levels, int chests, int characters) {
        if (completedLevels.length != levels || openedChests.length != chests
            || emptiedChests.length != chests || talkedCharacters.length != characters) return false;
        for (int i : weaponChests) if (i < 0 || i >= chests) return false;
        for (int i : spellChests) if (i < 0 || i >= chests) return false;
        return true;
    }
}
