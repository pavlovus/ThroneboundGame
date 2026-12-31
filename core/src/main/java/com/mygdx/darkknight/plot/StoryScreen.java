package com.mygdx.darkknight.plot;

import com.mygdx.darkknight.Ui;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.mygdx.darkknight.TbGame;
import com.mygdx.darkknight.menus.EndMenu;
import com.mygdx.darkknight.menus.StartMenu;

public class StoryScreen {
    private TbGame game;
    private StoryManager storyManager;

    private Stage stage;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;

    private Texture panelTexture;
    private BitmapFont font;
    private BitmapFont ukrFont;
    private BitmapFont speakerFont;
    private BitmapFont hintFont;
    private GlyphLayout layout;
    private boolean end = true;
    private boolean visible;
    private boolean finished = false;
    /** Палець, що натиснув "говорити", ще на екрані: перші миті дотик не гортає діалог. */
    private static final float TAP_DELAY = 0.25f;
    private float shownTime = 0f;

    private Table endTable;
    private Label endLabel;
    private TextButton option1;
    private TextButton option2;

    public StoryScreen(TbGame game, StoryManager storyManager) {
        this(game, storyManager, false);
    }

    public StoryScreen(TbGame game, StoryManager storyManager, boolean end) {
        this.game = game;
        this.storyManager = storyManager;
        this.end = end;

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();

        panelTexture = new Texture(Gdx.files.internal("plotPanel.png"));
        font = Ui.font("medievalLightFontBigger.fnt");
        font.setColor(Color.valueOf("#C0C0C0"));

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("Moyenage.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter smallParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        smallParam.size = Math.round(36 * Ui.textScale());
        smallParam.characters = "абвгґдеєжзиіїйклмнопрстуфхцчшщьюяАБВГҐДЕЄЖЗИІЇЙКЛМНОПРСТУФХЦЧШЩЬЮЯabcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789,.!?-—:;()[]…«»’ ";
        smallParam.magFilter = Texture.TextureFilter.Nearest;
        smallParam.minFilter = Texture.TextureFilter.Nearest;

        ukrFont = generator.generateFont(smallParam);
        ukrFont.setColor(Color.valueOf("#C0C0C0"));
        generator.dispose();

        speakerFont = Ui.font("medievalLightFontBiggest.fnt");
        speakerFont.setColor(Color.valueOf("#C0C0C0"));

        hintFont = Ui.font("medievalLightFont2.fnt");
        hintFont.setColor(Color.valueOf("#808080"));

        layout = new GlyphLayout();

        setupEndScreenUI();
    }

    /** Той самий діалог на тому самому місці, але розставлений під новий розмір екрана. */
    public StoryScreen copyForNewSize() {
        StoryScreen copy = new StoryScreen(game, storyManager, end);
        copy.finished = finished;
        copy.endTable.setVisible(finished);
        return copy;
    }

    private boolean isContinuePressed() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) return true;
        return Ui.isTouch() && Gdx.input.justTouched() && shownTime > TAP_DELAY;
    }

    private void setupEndScreenUI() {
        BitmapFont labelFont = Ui.font("medievalLightFontBiggest.fnt");
        Label.LabelStyle labelStyle = new Label.LabelStyle(labelFont, Color.WHITE);

        endLabel = new Label("It's time to choose your destiny. Put on the crown or smash it to pieces.", labelStyle);

        endLabel.setWrap(true);
        endLabel.setAlignment(Align.center);

        BitmapFont buttonFont = Ui.font("medievalLightFontBigger.fnt");
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = buttonFont;
        buttonStyle.fontColor = Color.WHITE;

        Texture textureUp = new Texture(Gdx.files.internal("startButtonImage.png"));
        Texture textureOver = new Texture(Gdx.files.internal("startButtonOver.png"));
        Texture textureDown = new Texture(Gdx.files.internal("startButtonClicked.png"));

        buttonStyle.up = new TextureRegionDrawable(new TextureRegion(textureUp));
        buttonStyle.over = new TextureRegionDrawable(new TextureRegion(textureOver));
        buttonStyle.down = new TextureRegionDrawable(new TextureRegion(textureDown));

        option1 = new TextButton("Put on the Crown", buttonStyle);
        option1.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Ui.playClick();
                hide();
                Ui.switchScreen(new EndMenu("badEnding.png", "badEndingMusic.mp3"));
            }
        });
        option2 = new TextButton("Break the Crown", buttonStyle);
        option2.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Ui.playClick();
                hide();
                Ui.switchScreen(new EndMenu("goodEnding.png", "goodEndingMusic.mp3"));
            }
        });

        endTable = new Table();
        endTable.setFillParent(true);
        endTable.center();

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        endTable.add(endLabel).colspan(2).width(screenWidth * 0.9f).padBottom(screenHeight * 0.1f).row();
        endTable.add(option1).width(Ui.width() * 33/100).height(screenHeight * 18/100).padRight(screenWidth * 0.05f);
        endTable.add(option2).width(Ui.width() * 33/100).height(screenHeight * 18/100);
        endTable.setVisible(false);

        stage.addActor(endTable);

    }

    public void show() {
        Gdx.input.setInputProcessor(stage);
        visible = true;
    }

    public void hide() {
        Gdx.input.setInputProcessor(null);
        visible = false;
    }

    public boolean isVisible() {
        return visible;
    }

    public void render() {
        if (!visible) return;

        shownTime += Gdx.graphics.getDeltaTime();
        if (!finished && isContinuePressed()) {
            if (storyManager.hasNext()) {
                storyManager.nextScene();
            } else {
                if (!end) {
                    hide();
                    Gdx.input.setInputProcessor(null);
                    game.setPlotActive(false);
                } else {
                    finished = true;
                    endTable.setVisible(true);
                }
            }
        }

        // Затемнення
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.7f);
        shapeRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        if (!finished) {
            batch.begin();

            float screenWidth = Gdx.graphics.getWidth();
            float screenHeight = Gdx.graphics.getHeight();
            // Більшим літерам треба більше місця, а на планшетах 4:3 рядки ще й коротші
            float touchHeight = screenWidth < screenHeight * 1.6f ? 0.68f : 0.6f;
            float panelHeight = screenHeight * (Ui.isTouch() ? touchHeight : 0.5f);

            batch.draw(panelTexture, 0, 0, screenWidth, panelHeight);

            Cutscene scene = storyManager.getCurrentScene();
            if (scene != null) {
                speakerFont.draw(batch, scene.getSpeaker(), screenWidth * 0.16f, panelHeight + 5);

                float textX = screenWidth * 0.12f;
                float textY = panelHeight - screenHeight * 0.14f;
                float textWidth = screenWidth * 0.8f;

                layout.setText(font, scene.getText(), font.getColor(), textWidth, Align.left, true);
                font.draw(batch, layout, textX, textY);

                float textUkrY = Math.min(panelHeight - screenHeight * 0.26f, textY - layout.height - screenHeight * 0.045f);

                layout.setText(ukrFont, scene.getUkrText(), ukrFont.getColor(), textWidth, Align.left, true);
                ukrFont.draw(batch, layout, textX, textUkrY);

                layout.setText(hintFont, Ui.isTouch() ? "Tap to continue" : "Space - continue");
                hintFont.draw(batch, layout, screenWidth * 0.84f - layout.width, screenHeight * 0.135f);
            }

            batch.end();
        }

        stage.act();
        stage.draw();
    }

    public void dispose() {
        stage.dispose();
        shapeRenderer.dispose();
        batch.dispose();
        panelTexture.dispose();
        font.dispose();
        ukrFont.dispose();
        speakerFont.dispose();
        hintFont.dispose();
    }
}
