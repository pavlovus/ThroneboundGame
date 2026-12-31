package com.mygdx.darkknight;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** Спільні дрібниці інтерфейсу: масштаб під роздільність екрана, звук кнопок, зміна екранів. */
public final class Ui {
    /** Висота екрана, під яку підбиралися розміри шрифтів. */
    private static final float REFERENCE_HEIGHT = 1080f;

    private static Sound clickSound;

    private Ui() {
    }

    public static float scale() {
        return Gdx.graphics.getHeight() / REFERENCE_HEIGHT;
    }

    /** Завантажує bitmap-шрифт так, щоб на 720p, 1080p і 4K він займав однакову частку екрана. */
    public static BitmapFont font(String path) {
        BitmapFont font = new BitmapFont(Gdx.files.internal(path));
        float scale = scale();
        if (Math.abs(scale - 1f) > 0.01f) {
            for (TextureRegion region : font.getRegions()) {
                region.getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            }
            font.getData().setScale(scale);
        }
        return font;
    }

    public static void playClick() {
        if (clickSound == null) {
            clickSound = Gdx.audio.newSound(Gdx.files.internal("startButtonSound.mp3"));
        }
        clickSound.play();
    }

    /**
     * Перемикає екран і звільняє старий уже після поточного кадру:
     * метод викликають з обробників кнопок, які належать старому екрану.
     */
    public static void switchScreen(Screen next) {
        Game game = (Game) Gdx.app.getApplicationListener();
        Screen old = game.getScreen();
        game.setScreen(next);
        if (old != null) {
            Gdx.app.postRunnable(old::dispose);
        }
    }
}
