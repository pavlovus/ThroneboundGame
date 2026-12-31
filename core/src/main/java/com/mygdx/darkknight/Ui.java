package com.mygdx.darkknight;

import com.badlogic.gdx.Application;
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
    private static final float TOUCH_TEXT = 1.35f;
    /** Щільність пікселів телефона, на якому 1080 пікселів заввишки, і наскільки більшим може бути планшет. */
    private static final float PHONE_DENSITY = 2.625f;
    private static final float MAX_TABLET_SCALE = 1.3f;

    private static Sound clickSound;

    private Ui() {
    }

    /** Керуємо пальцями, а не мишею. -Dthronebound.touch=true вмикає це й на комп'ютері, для перевірки. */
    public static boolean isTouch() {
        return Gdx.app.getType() == Application.ApplicationType.Android || Boolean.getBoolean("thronebound.touch");
    }

    public static float scale() {
        return Gdx.graphics.getHeight() / REFERENCE_HEIGHT;
    }

    /** Масштаб ігрового інтерфейсу: на планшеті кнопки лишаються під розмір пальця, а не екрана. */
    public static float hudScale() {
        if (Gdx.app.getType() != Application.ApplicationType.Android) return scale();
        return Math.min(scale(), Gdx.graphics.getDensity() * MAX_TABLET_SCALE / PHONE_DENSITY);
    }

    /** Телефон менший за монітор, тож літери на ньому займають більшу частку екрана. */
    public static float textScale() {
        return isTouch() ? scale() * TOUCH_TEXT : scale();
    }

    /** Ширина екрана 16:9 такої ж висоти. На довгих телефонах елементи беруть пропорції від неї. */
    public static float width() {
        return Math.min(Gdx.graphics.getWidth(), Gdx.graphics.getHeight() * 16 / 9f);
    }

    public static float buttonWidth() {
        return width() * (isTouch() ? 0.28f : 0.22f);
    }

    public static float buttonHeight() {
        return Gdx.graphics.getHeight() * (isTouch() ? 0.145f : 0.12f);
    }

    // Відступи від вирізу камери. Гра повертається на 180°, тож беремо однакові з обох боків
    public static float safeLeft() {
        return Math.max(Gdx.graphics.getSafeInsetLeft(), Gdx.graphics.getSafeInsetRight());
    }

    public static float safeRight() {
        return safeLeft();
    }

    public static float safeTop() {
        // Кути телефонів заокруглені, тож панелі не притискаємо впритул
        return Gdx.graphics.getSafeInsetTop() + (isTouch() ? 14 * hudScale() : 0);
    }

    public static float safeBottom() {
        return Gdx.graphics.getSafeInsetBottom();
    }

    /** Картинка на весь екран: на екранах, довших за 16:9, обрізається, а не розтягується. */
    public static TextureRegion cover(Texture texture) {
        TextureRegion region = new TextureRegion(texture);
        float extra = Gdx.graphics.getWidth() / width();
        if (extra > 1.01f) {
            int visible = Math.round(texture.getHeight() / extra);
            region.setRegion(0, (texture.getHeight() - visible) / 2, texture.getWidth(), visible);
        }
        return region;
    }

    /** Завантажує bitmap-шрифт так, щоб на 720p, 1080p і 4K він займав однакову частку екрана. */
    public static BitmapFont font(String path) {
        return font(path, textScale());
    }

    public static BitmapFont font(String path, float scale) {
        BitmapFont font = new BitmapFont(Gdx.files.internal(path));
        if (Math.abs(scale - 1f) > 0.01f) {
            for (TextureRegion region : font.getRegions()) {
                region.getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            }
            font.getData().setScale(scale);
        }
        return font;
    }

    /** Android готує звук у фоні, тож вантажимо його ще до першого натискання. */
    static void load() {
        clickSound = Gdx.audio.newSound(Gdx.files.internal("startButtonSound.mp3"));
    }

    public static void playClick() {
        if (clickSound == null) load();
        clickSound.play();
    }

    /** Статика переживає закриття гри на Android, а звуки й текстури - ні. */
    static void dispose() {
        if (clickSound != null) clickSound.dispose();
        clickSound = null;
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
