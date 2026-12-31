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
        try {
            Preferences preferences = Gdx.app.getPreferences(PREFERENCES);
            preferences.putString(KEY, new Json().toJson(this));
            preferences.flush();
        } catch (RuntimeException e) {
            // Немає прав чи місця на диску - не привід ламати гру: до виходу чекпоінт працює з пам'яті
            Gdx.app.error("Checkpoint", "Не вдалося зберегти чекпоінт", e);
        }
    }

    /** @return останній чекпоінт або null, якщо його немає чи файл пошкоджено */
    public static Checkpoint load() {
        try {
            String json = Gdx.app.getPreferences(PREFERENCES).getString(KEY, "");
            if (json.isEmpty()) return null;
            Checkpoint checkpoint = new Json().fromJson(Checkpoint.class, json);
            return checkpoint != null && checkpoint.isComplete() ? checkpoint : null;
        } catch (RuntimeException e) {
            Gdx.app.error("Checkpoint", "Збереження пошкоджене, ігнорую його", e);
            return null;
        }
    }

    private boolean isComplete() {
        return completedLevels != null && openedChests != null && emptiedChests != null
            && talkedCharacters != null && weaponChests != null && spellChests != null && maxArmor > 0;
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
