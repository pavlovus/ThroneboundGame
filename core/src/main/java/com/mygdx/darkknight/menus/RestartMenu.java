package com.mygdx.darkknight.menus;

import com.mygdx.darkknight.Ui;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.mygdx.darkknight.TbGame;

public class RestartMenu {
    private TbGame game;
    private Stage stage;
    private ShapeRenderer shapeRenderer;
    private Texture titleTexture;
    private boolean visible;
    private TextButton resumeButton;
    private boolean disposed = false;
    private Music music;

    public RestartMenu(TbGame game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());

        float screenHeight = Gdx.graphics.getHeight();

        BitmapFont font = Ui.font("medievalLightFont.fnt");

        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font;
        textButtonStyle.fontColor = Color.BLACK;

        music = Gdx.audio.newMusic(Gdx.files.internal("death.mp3"));
        Texture textureUp = new Texture(Gdx.files.internal("startButtonImage.png"));
        Texture textureOver = new Texture(Gdx.files.internal("startButtonOver.png"));
        Texture textureDown = new Texture(Gdx.files.internal("startButtonClicked.png"));
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.up = new TextureRegionDrawable(new TextureRegion(textureUp));
        style.over = new TextureRegionDrawable(new TextureRegion(textureOver));
        style.down = new TextureRegionDrawable(new TextureRegion(textureDown));
        style.font = font;
        style.fontColor = Color.valueOf("C0C0C0");

        shapeRenderer = new ShapeRenderer();

        titleTexture = new Texture(Gdx.files.internal("deathTitle.png"));

        Image titleImage = new Image(titleTexture);
        titleImage.setSize(Ui.width()*37/100, screenHeight*52/100);
        titleImage.setPosition(
            (Gdx.graphics.getWidth() - titleImage.getWidth()) / 2f,  // Центрування по ширині
            Gdx.graphics.getHeight() - titleImage.getHeight()   // Відступ від верху
        );

        stage.addActor(titleImage);

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.padTop(screenHeight*46/100);

        resumeButton = new TextButton("Restart", style);
        TextButton exitButton = new TextButton("Exit game", style);
        TextButton mainMenuButton = new TextButton("Main menu", style);

        table.add(resumeButton).width(Ui.buttonWidth()).height(Ui.buttonHeight()).padBottom(screenHeight * (Ui.isTouch() ? 2 : 3) / 100f);
        table.row();
        table.add(mainMenuButton).width(Ui.buttonWidth()).height(Ui.buttonHeight()).padBottom(screenHeight * (Ui.isTouch() ? 2 : 3) / 100f);
        table.row();
        table.add(exitButton).width(Ui.buttonWidth()).height(Ui.buttonHeight()).padBottom(screenHeight * (Ui.isTouch() ? 2 : 3) / 100f);

        stage.addActor(table);


        resumeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Ui.playClick();
                hide();
                Ui.switchScreen(new TbGame(game.getCheckpoint()));
            }
        });

        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Ui.playClick();
                Gdx.app.exit(); // Вийти з гри
            }
        });

        mainMenuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Ui.playClick();
                hide();
                Ui.switchScreen(new StartMenu());
            }
        });
    }

    public void show() {
        music.play();
        resumeButton.setText(game.getCheckpoint() != null ? "Last checkpoint" : "Restart");
        Gdx.input.setInputProcessor(stage);
        visible = true;
    }

    public void hide() {
        music.stop();
        Gdx.input.setInputProcessor(null); // повертає обробку вводу грі
        visible = false;
    }

    public boolean isVisible() {
        return visible;
    }

    public void render() {
        if (!visible) return;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.7f);
        shapeRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        stage.act();
        stage.draw();
    }

    public void dispose() {
        if (disposed) return;
        disposed = true;
        stage.dispose();
        shapeRenderer.dispose();
        titleTexture.dispose();
        music.dispose();
    }
}
