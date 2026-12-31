package com.mygdx.darkknight.menus;

import com.mygdx.darkknight.Checkpoint;
import com.mygdx.darkknight.Assets;
import com.mygdx.darkknight.Ui;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.audio.Music;
import com.mygdx.darkknight.TbGame;


public class StartMenu implements Screen {
    private Stage stage;
    private Texture backgroundTexture;
    private Texture titleTexture;
    private Texture subtitleTexture;
    private Texture textureUp;
    private Texture textureOver;
    private Texture textureDown;
    private TextButton startButton;
    private TextButton exitButton;
    private BitmapFont font;
    private Music backgroundMusic;
    private float alpha = 0;
    private final int screenWidth = Gdx.graphics.getWidth();
    private final int screenHeight = Gdx.graphics.getHeight();

    public StartMenu() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);


        backgroundTexture = new Texture(Gdx.files.internal("startingMenuImage.png"));
        Image backgroundImage = new Image(Ui.cover(backgroundTexture));
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);

        titleTexture = new Texture(Gdx.files.internal("title.png"));


        Image titleImage = new Image(titleTexture);
        titleImage.setSize(Ui.width()*37/100, screenHeight*65/100);
        titleImage.setPosition(
            (Gdx.graphics.getWidth() - titleImage.getWidth()) / 2f,  // Центрування по ширині
            Gdx.graphics.getHeight() - titleImage.getHeight()   // Відступ від верху
        );

        stage.addActor(titleImage);

        subtitleTexture = new Texture(Gdx.files.internal("subtitle.png"));

        Image subtitleImage = new Image(subtitleTexture);
        subtitleImage.setSize(Ui.width()*37/100, screenHeight*65/100);
        subtitleImage.setPosition(
            (Gdx.graphics.getWidth() - subtitleImage.getWidth()) / 2f,  // Центрування по ширині
            Gdx.graphics.getHeight() - subtitleImage.getHeight() - screenHeight/5  // Відступ від верху
        );

        stage.addActor(subtitleImage);


        // Завантаження музики
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("startMusic.mp3"));
        backgroundMusic.setLooping(true); // повторювати без кінця

        font = Ui.font("medievalLightFont.fnt");

        textureUp = new Texture(Gdx.files.internal("startButtonImage.png"));
        textureOver = new Texture(Gdx.files.internal("startButtonOver.png"));
        textureDown = new Texture(Gdx.files.internal("startButtonClicked.png"));
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.up = new TextureRegionDrawable(new TextureRegion(textureUp));
        style.over = new TextureRegionDrawable(new TextureRegion(textureOver));
        style.down = new TextureRegionDrawable(new TextureRegion(textureDown));
        style.font = font;
        style.fontColor = Color.valueOf("C0C0C0");

        // Кнопки Start Game і Exit тепер будуть використовувати цей стиль
        Checkpoint checkpoint = Checkpoint.loadLatest();
        TextButton continueButton = new TextButton("Continue", style);
        continueButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Ui.playClick();
                Ui.switchScreen(new LoadingScreen((Game) Gdx.app.getApplicationListener(), checkpoint));
            }
        });

        // Старе збереження перезапишеться лише після першого боса нової гри
        startButton = new TextButton(checkpoint != null ? "New Game" : "Start Game", style);
        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Ui.playClick();
                Ui.switchScreen(new LoadingScreen((Game) Gdx.app.getApplicationListener(), null));
            }
        });

        exitButton = new TextButton("Exit", style);
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Ui.playClick();
                Gdx.app.exit();
            }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.padTop(screenHeight*65/100);

        if (Ui.isTouch()) {
            // Під пальці кнопки більші, тож стоять у ряд
            for (TextButton button : checkpoint != null
                ? new TextButton[]{continueButton, startButton, exitButton} : new TextButton[]{startButton, exitButton}) {
                table.add(button).width(Ui.buttonWidth()).height(Ui.buttonHeight()).pad(0, screenHeight / 100, 0, screenHeight / 100);
            }
        } else {
            // Три кнопки мають влізти туди ж, де були дві
            float buttonHeight = screenHeight * (checkpoint != null ? 9.5f : 12f) / 100;
            float buttonGap = screenHeight * (checkpoint != null ? 1.5f : 3f) / 100;
            if (checkpoint != null) {
                table.add(continueButton).width(Ui.buttonWidth()).height(buttonHeight).padBottom(buttonGap);
                table.row();
            }
            table.add(startButton).width(Ui.buttonWidth()).height(buttonHeight).padBottom(buttonGap);
            table.row();
            table.add(exitButton).width(Ui.buttonWidth()).height(buttonHeight).padBottom(buttonGap);
        }
        stage.addActor(table);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACK)) Gdx.app.exit();
        if (Gdx.input.getInputProcessor() != stage) {
            Gdx.input.setInputProcessor(stage);
        }
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (alpha < 1f) {
            alpha += delta; // або alpha += delta * 0.5f; для повільнішого ефекту
            if (alpha > 1f) alpha = 1f;
        }

        stage.getBatch().setColor(1, 1, 1, alpha);
        stage.act(delta);
        stage.draw();
        stage.getBatch().setColor(1, 1, 1, 1); // reset

        // М’яке затемнення поверх
        Gdx.gl.glEnable(GL20.GL_BLEND);
        stage.getBatch().begin();
        stage.getBatch().setColor(0, 0, 0, 1f - alpha); // Чорне перекриття, що зникає
        stage.getBatch().draw(Assets.pixel(), 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        stage.getBatch().end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    @Override
    public void resize(int width, int height) {
        if (width == 0 || height == 0) return;
        if (width != screenWidth || height != screenHeight) {
            Gdx.app.postRunnable(() -> Ui.switchScreen(new StartMenu())); // меню розставлене під конкретний розмір
            return;
        }
        stage.getViewport().update(width, height, true);
    }
    @Override
    public void show() {
        if (!backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
        Pixmap original = new Pixmap(Gdx.files.internal("cursorThronebound.png"));
        Pixmap scaled = new Pixmap(32, 32, original.getFormat()); // новий розмір

        // Масштабування вручну
        scaled.drawPixmap(original,
            0, 0, original.getWidth(), original.getHeight(),  // джерело
            0, 0, 32, 32                                       // призначення
        );

        Cursor cursor = Gdx.graphics.newCursor(scaled, 0, 0);
        Gdx.graphics.setCursor(cursor);

        // Обов'язково очистити ресурси
        original.dispose();
        scaled.dispose();
    }


    @Override public void resume() {}
    @Override public void pause() {}
    @Override public void hide() {
        backgroundMusic.stop();
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
        titleTexture.dispose();
        subtitleTexture.dispose();
        textureUp.dispose();
        font.dispose();
        backgroundMusic.dispose();
        textureOver.dispose();
        textureDown.dispose();
        Gdx.input.setInputProcessor(null);
    }
}
