package com.mygdx.darkknight.plot;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MultiStoryManager {
    private Map<String, StoryManager> managers = new HashMap<>();

    public MultiStoryManager(String jsonFilePath) {
        loadAllManagers(jsonFilePath);
    }

    private void loadAllManagers(String filePath) {
        Json json = new Json();
        FileHandle file = Gdx.files.internal(filePath);
        JsonValue root = json.fromJson(null, file);

        for (JsonValue entry : root) {
            String key = entry.name;
            ArrayList<Cutscene> scenes = new ArrayList<>();
            for (JsonValue sceneJson : entry.get("scenes")) {
                Cutscene scene = json.readValue(Cutscene.class, sceneJson);
                // У шрифтах немає частини типографських знаків - без заміни вони просто зникають з тексту
                scene.setText(scene.getText().replace('’', '\'').replace('“', '"').replace('”', '"')
                    .replace("—", "-").replace("…", "..."));
                scene.setUkrText(quotesToGuillemets(scene.getUkrText().replace('\'', '’')));
                scenes.add(scene);
            }
            managers.put(key, new StoryManager(scenes));
        }
    }

    private static String quotesToGuillemets(String text) {
        StringBuilder result = new StringBuilder(text.length());
        boolean open = false;
        for (char c : text.toCharArray()) {
            if (c == '"') {
                result.append(open ? '»' : '«');
                open = !open;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    public StoryManager getManager(String name) {
        return managers.get(name);
    }
}
