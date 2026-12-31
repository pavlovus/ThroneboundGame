package com.mygdx.darkknight;

import com.badlogic.gdx.audio.Sound;

/** Короткий ефект. На відміну від Music грає без затримки, а це на телефоні чутно в кожному ударі. */
public class Sfx {
    private final Sound sound;

    Sfx(Sound sound) {
        this.sound = sound;
    }

    public void play() {
        sound.play();
    }

    public void stop() {
        sound.stop();
    }

    void dispose() {
        sound.dispose();
    }
}
