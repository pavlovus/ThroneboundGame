package com.mygdx.darkknight;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mygdx.darkknight.menus.StartMenu;

/** Спільна точка входу для комп'ютера й телефона. */
public class MainGame extends Game {
    @Override
    public void create() {
        Gdx.input.setCatchKey(Input.Keys.BACK, true); // "назад" - це пауза, а не вихід
        Ui.load();
        setScreen(new StartMenu());
    }

    @Override
    public void dispose() {
        super.dispose();
        if (getScreen() != null) getScreen().dispose();
        // На Android процес живе й після виходу: наступний запуск має завантажити все наново
        Ui.dispose();
        Assets.dispose();
    }
}
