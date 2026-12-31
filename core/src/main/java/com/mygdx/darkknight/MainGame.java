package com.mygdx.darkknight;

import com.badlogic.gdx.Game;
import com.mygdx.darkknight.menus.StartMenu;

/** Спільна точка входу для комп'ютера й телефона. */
public class MainGame extends Game {
    @Override
    public void create() {
        setScreen(new StartMenu());
    }
}
