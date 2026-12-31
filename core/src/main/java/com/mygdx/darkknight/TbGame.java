package com.mygdx.darkknight;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.mygdx.darkknight.bosses.FirstBossFightLevel;
import com.mygdx.darkknight.bosses.SecondBossFightLevel;
import com.mygdx.darkknight.bosses.ThirdBossFightLevel;
import com.mygdx.darkknight.controls.KeyboardMouseControls;
import com.mygdx.darkknight.controls.PlayerControls;
import com.mygdx.darkknight.controls.TouchControls;
import com.mygdx.darkknight.effects.*;
import com.mygdx.darkknight.enemies.Enemy;
import com.mygdx.darkknight.levels.*;
import com.mygdx.darkknight.menus.PauseMenu;
import com.mygdx.darkknight.menus.RestartMenu;
import com.mygdx.darkknight.plot.MultiStoryManager;
import com.mygdx.darkknight.plot.PlotCharacter;
import com.mygdx.darkknight.plot.StoryManager;
import com.mygdx.darkknight.plot.StoryScreen;
import com.mygdx.darkknight.weapons.*;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TbGame implements Screen {
    /** На сенсорному екрані панелі трохи більші: їх читають з маленького дисплея, а зброю вибирають пальцем. */
    private static final float TOUCH_HUD = 1.25f;
    /** Умовний екран 16:9, від якого панелі беруть розміри, і краї, до яких вони притиснуті. */
    private float hudWidth, hudHeight, hudLeft, hudRight, hudTop;
    private float barWidth, barHeight, barMargin;
    private float effectIconSize, effectPadding;
    private final float EFFECT_ANIM_DURATION = 0.3f;
    private PlayerControls controls;
    private TouchControls touch; // те саме, що controls, або null на комп'ютері
    private AimRenderer aimRenderer;
    private boolean facingLeft = false;
    private int lastHealth;
    private float vibrationPause = 0f;
    private GameMap gameMap;
    private OrthographicCamera camera;
    private PauseMenu pauseMenu;
    private RestartMenu restartMenu;
    private StoryScreen storyScreen;
    private boolean isPaused = false;
    private boolean gameOver = false;
    private boolean plotActive = false;
    private SpriteBatch batch;
    private SpriteBatch uiBatch; // окремий шар для рендеру графічних ефектів, того, що лишатиметься нерухомим
    private ShapeRenderer shapeRenderer;
    private Hero hero;
    private Weapon weapon;
    private Texture barBackgroundTexture;
    private Texture heartTexture;
    private Texture shieldTexture;
    private Texture effectBackgroundTexture;
    private List<Bullet> bullets;
    private BitmapFont font;
    private BitmapFont smallFont;
    private final Map<Character, Float> effectAnimationTimers = new HashMap<>();
    private BitmapFont countFont;
    private GlyphLayout layout;
    private int width, height;
    private List<Enemy> enemies;
    private Texture defaultFrameTexture;
    private Texture selectedFrameTexture;
    private int selectedWeaponIndex = 0;
    private float animationTimer = 0f;
    private final float ANIMATION_DURATION = 0.2f;
    private ScreenFader fader = new ScreenFader();

    private List<Enemy> enemiesToAdd = new ArrayList<>();

    private List<FightLevel> fightLevels = new ArrayList<>();
    private List<Chest> chests = new ArrayList<>();
    private List<PlotCharacter> characters = new ArrayList<>();
    private Inventory inventory;
    private String currentLevelState = "INACTIVE";

    private List<Rectangle> weaponIconBounds = new ArrayList<>();
    private Music backgroundMusic;
    private Sfx chooseSound;
    private Sfx spellSound;
    private Sfx chestSound;
    private boolean musicPlaying = false;

    /** Скільки світу видно по вертикалі: однаково на будь-якому моніторі (на 1080p - як і було). */
    private static final float WORLD_VIEW_HEIGHT = 540f;
    /** На телефоні трохи ближче, інакше герой завбільшки з мураху. Ушир видно не менше, ніж на моніторі. */
    private static final float TOUCH_VIEW_HEIGHT = 480f;
    /** Довші кадри (підвантаження, згорнуте вікно) обрізаємо, щоб ніхто не проскочив крізь стіну. */
    private static final float MAX_DELTA = 1 / 20f;
    /** Кулі рухаються двома кроками за кадр: на цій швидкості збалансована вся гра. */
    private static final int BULLET_STEPS = 2;
    // Портали після босів. Зони навмисно ширші за сам прохід: інакше краєм можна вийти за межі мапи
    private static final Rectangle FIRST_PORTAL = new Rectangle(4300, 4520, 200, 120);
    private static final Rectangle SECOND_PORTAL = new Rectangle(5800, 9620, 250, 120);
    private static final float HINT_DURATION = 12f;
    private static final String TOUCH_HINT =
        "Left stick - move    Right stick - drag, aim, release. Tap - quick attack, hold - keep attacking";
    private static final String CONTROLS_HINT =
        "WASD - move    Mouse - aim and attack    1-6 - weapons    F G H - spells    Enter - interact    Esc - pause";
    private float hintTimer = HINT_DURATION;

    private static final float CHECKPOINT_NOTICE_DURATION = 4f;
    private float checkpointNoticeTimer = 0f;
    private Checkpoint checkpoint; // null, поки в цьому проходженні не переможено жодного боса
    private Checkpoint loaded;     // з чого продовжуємо: чекпоінт або місце, де вийшли з гри
    private Checkpoint safeState;  // останній спокійний момент: на нього повернемось, якщо зараз вийти
    private float safeStateTimer = 0f;
    private static final float SAFE_STATE_INTERVAL = 0.5f;
    private static final float AUTOSAVE_INTERVAL = 10f;
    private float autosaveTimer = AUTOSAVE_INTERVAL;
    private long run; // відрізняє це проходження від інших збережених
    private Weapon[] chestWeapons; // початковий вміст скринь за їхнім номером
    private Effect[] chestEffects;

    /** Нова гра. */
    public TbGame() {
        this(null);
    }

    /** Продовження зі збереження; null - нова гра. */
    public TbGame(Checkpoint saved) {
        loaded = saved;
        checkpoint = saved != null && saved.suspended ? saved.respawn : saved;
        run = saved != null ? saved.run : 0;
    }

    @Override
    public void show() {
        // Завантажуємо всі текстури
        Assets.load();

        pauseMenu = new PauseMenu(this);
        restartMenu = new RestartMenu(this);
        gameMap = new GameMap("FirstMap.tmx");
        camera = new OrthographicCamera();
        if (Ui.isTouch()) {
            touch = new TouchControls();
            controls = touch;
        } else {
            controls = new KeyboardMouseControls();
        }

        batch = new SpriteBatch();
        uiBatch = new SpriteBatch();
        layout = new GlyphLayout();
        updateScreenSize();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("pixelText.otf"));
        FreeTypeFontGenerator.FreeTypeFontParameter smallParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        smallParam.size = Ui.isTouch() ? 14 : 10;
        smallFont = generator.generateFont(smallParam);
        generator.dispose();

        defaultFrameTexture = new Texture(Gdx.files.internal("weaponBar.png"));
        selectedFrameTexture = new Texture(Gdx.files.internal("weaponBarOver.png"));
        effectBackgroundTexture = new Texture("spellsBar.png");

        shapeRenderer = new ShapeRenderer();
        barBackgroundTexture = new Texture(Gdx.files.internal("barBackground.png"));
        heartTexture = new Texture(Gdx.files.internal("heart.png"));
        shieldTexture = new Texture(Gdx.files.internal("shield.png"));


        bullets = new ArrayList<>();
        enemies = new ArrayList<>();
        aimRenderer = new AimRenderer(shapeRenderer, gameMap, enemies);

        Weapon bow = new BowWeapon("sprites/bowEpic.png", 1, 32, 64, "sprites/arrowEpic.png");
        Weapon sword = new SwordWeapon("sprites/swordEpic.png", 3, 32, 32);
        Weapon magic = new MagicWeapon("sprites/magicWand.png", 3, 32, 32, "sprites/fireball.png");
        Weapon wizard = new WizardWeapon("sprites/magicStaff.png", 1, 32, 32, "sprites/spark.png");
        Weapon axe = new AxeWeapon("sprites/axeEpic.png", 3, 32, 32);
        Weapon mace = new MaceWeapon("sprites/mace.png", 3, 32, 32, "sprites/maceHit.png",32);
        weapon = sword;
        hero = new Hero("sprites/hero1.png",11*32, (600-595)*32, 100, 10, sword);
        centerCameraOnHero();
        //150 : 88 Королева
        //156 : 318 Jester
        //154 : 480 Butcher
        //11 : 595

        fightLevels.add(new FirstLevel(3130, 70, 640, 380, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new SecondLevel(3072, 1470, 1128, 576, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new ThirdLevel(2241, 2592, 1248, 701, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new FirstBossFightLevel(3933, 3713, 904, 768, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new FourthLevel(3709, 5281, 969, 639, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new FifthLevel(322, 6174, 997, 419, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new SixthLevel(4798, 7550, 1288, 546, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new SeventhLevel(2367, 8896, 1481, 480, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new SecondBossFightLevel(5123, 8900, 994, 669, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new EighthLevel(2433, 9919, 965, 706, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new NinthLevel(3518, 11905, 841, 669, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new TenthLevel(3363, 13311, 1157, 510, gameMap, bullets, enemiesToAdd));
        fightLevels.add(new ThirdBossFightLevel(3234, 16093, 1438, 674, gameMap, bullets, enemiesToAdd));

        Chest chest11 = new Chest(151, 587, new Regeneration(20f, 1, 2f, Assets.texture("regeneration.png")));
        Chest chest21 = new Chest(4, 511, axe);
        Chest chest31 = new Chest(6, 511, new Power(15f, 2, Assets.texture("power.png")));
        Chest chest41 = new Chest(123, 248, new Power(15f, 2, Assets.texture("power.png")));
        Chest chest51 = new Chest(166, 216, new Swiftness(10f, 500, Assets.texture("swiftness.png")));
        Chest chest61 = new Chest(162, 216, new Regeneration(20f, 1, 2f, Assets.texture("regeneration.png")));
        Chest chest71 = new Chest(52, 286, wizard);
        Chest chest81 = new Chest(72, 407, new Power(15f, 2, Assets.texture("power.png")));
        Chest chest91 = new Chest(95, 359, new Regeneration(20f, 1, 2f, Assets.texture("regeneration.png")));
        Chest chest111 = new Chest(100, 359, new Swiftness(10f, 500, Assets.texture("swiftness.png")));
        Chest chest121 = new Chest(17, 284, new Regeneration(20f, 1, 2f, Assets.texture("regeneration.png")));
        Chest chest131 = new Chest(20, 284, new Swiftness(10f, 500, Assets.texture("swiftness.png")));
        Chest chest141 = new Chest(164, 216, bow);
        Chest chest151 = new Chest(78, 444, new Regeneration(20f, 1, 2f, Assets.texture("regeneration.png")));
        Chest chest161 = new Chest(157, 508, magic);
        Chest chest171 = new Chest(159, 508, new Swiftness(10f, 500, Assets.texture("swiftness.png")));
        Chest chest181 = new Chest(161, 508, new Power(15f, 2, Assets.texture("power.png")));
        Chest chest191 = new Chest(127, 386, mace);
        Chest chest201 = new Chest(129, 386, new Regeneration(20f, 1, 2f, Assets.texture("regeneration.png")));
        chests.add(chest11);
        chests.add(chest21);
        chests.add(chest31);
        chests.add(chest41);
        chests.add(chest51);
        chests.add(chest61);
        chests.add(chest71);
        chests.add(chest81);
        chests.add(chest91);
        chests.add(chest111);
        chests.add(chest121);
        chests.add(chest131);
        chests.add(chest141);
        chests.add(chest151);
        chests.add(chest161);
        chests.add(chest171);
        chests.add(chest181);
        chests.add(chest191);
        chests.add(chest201);
        inventory = new Inventory(gameMap);
        MultiStoryManager multiManager = new MultiStoryManager("sprites/story.json");

        StoryManager intro = multiManager.getManager("olwen_intro");
        PlotCharacter introductionCharacter = new PlotCharacter(68, 594, intro, "sprites/hero1.png", false);
        characters.add(introductionCharacter);
        StoryManager enemyLore = multiManager.getManager("warden_hobb_enemies");
        PlotCharacter afterFirstFightCharacter = new PlotCharacter(160, 590, enemyLore, "sprites/hero1.png", false);
        characters.add(afterFirstFightCharacter);
        StoryManager crownLore = multiManager.getManager("brother_caelen_crown");
        PlotCharacter elfCharacter = new PlotCharacter(189, 549, crownLore, "sprites/hero1.png", false);
        characters.add(elfCharacter);
        StoryManager butcherLore = multiManager.getManager("marrek_butcher");
        PlotCharacter wizardCharacter = new PlotCharacter(192, 515, butcherLore, "sprites/hero1.png", false);
        characters.add(wizardCharacter);
        StoryManager secondIntro = multiManager.getManager("knight_reflection");
        PlotCharacter knightCharacter = new PlotCharacter(77, 406, secondIntro, "sprites/hero1.png", false);
        characters.add(knightCharacter);
        StoryManager loreAndJesterStory = multiManager.getManager("ghostly_chorus");
        PlotCharacter ghostCharacter = new PlotCharacter(132, 386, loreAndJesterStory, "sprites/hero1.png", false);
        characters.add(ghostCharacter);
        StoryManager jesterLore = multiManager.getManager("priest_of_truth");
        PlotCharacter priestCharacter = new PlotCharacter(44, 359, jesterLore, "sprites/hero1.png", false);
        characters.add(priestCharacter);
        StoryManager thirdIntro = multiManager.getManager("bramli_monologue");
        PlotCharacter dwarfCharacter = new PlotCharacter(54, 286, thirdIntro, "sprites/hero1.png", false);
        characters.add(dwarfCharacter);
        StoryManager heroLore = multiManager.getManager("veyric_monologue");
        PlotCharacter fighterCharacter = new PlotCharacter(141, 285, heroLore, "sprites/hero1.png", false);
        characters.add(fighterCharacter);
        StoryManager queenLore = multiManager.getManager("thaliel_monologue");
        PlotCharacter angelCharacter = new PlotCharacter(164, 179, queenLore, "sprites/hero1.png", false);
        characters.add(angelCharacter);
        StoryManager finalWords = multiManager.getManager("pale_widow_monologue");
        PlotCharacter finalCharacter = new PlotCharacter(125, 146, finalWords, "sprites/hero1.png", false);
        characters.add(finalCharacter);
        StoryManager crownDialogue = multiManager.getManager("final_crown_monologue");
        PlotCharacter crownCharacter = new PlotCharacter(186, 88, crownDialogue, "sprites/hero1.png", true);
        characters.add(crownCharacter);

        rememberChestContents();
        if (run == 0) run = System.currentTimeMillis();
        if (loaded != null) restore(loaded);
        lastHealth = hero.getHealth();

        // Завантаження музики
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("gameSound.mp3"));
        chooseSound = Assets.sound("chooseWeapon.mp3");
        spellSound = Assets.sound("spell.mp3");
        chestSound = Assets.sound("chest1.mp3");
        backgroundMusic.setLooping(true); // повторювати без кінця
        backgroundMusic.play();
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, MAX_DELTA);
        weapon = hero.getCurrentWeapon();
        boolean pausePressed = controls.isPausePressed();
        if (pausePressed && !gameOver && !plotActive) {
            isPaused = !isPaused;
            if (isPaused) {
                pauseMenu.show();
            } else {
                pauseMenu.hide();
            }
        }

        if (hero.isDead() && !gameOver) {
            gameOver = true;
            Checkpoint.clearSuspended();
            backgroundMusic.stop();
            restartMenu.show();
        }


        if (!isPaused && !gameOver && !plotActive) {
            // Обробка вводу, оновлення логіки лише коли гра не на паузі
            if (touch != null && Gdx.input.getInputProcessor() != touch) {
                touch.reset();
                Gdx.input.setInputProcessor(touch);
            }
            handleInput(delta);
            hero.updateEffects(delta);

            enemiesToAdd.clear();

            // Оновлення ворогів
            for (Enemy e : new ArrayList<>(enemies)) {
                for (int i = 0; i < e.getUpdatesPerFrame(); i++) {
                    e.update(hero, delta);
                }
            }

            enemies.addAll(enemiesToAdd);

            for (int step = 0; step < BULLET_STEPS; step++) {
                updateBullets(delta);
            }
            removeDeadEnemies();

            boolean bossDefeated = false;
            for (FightLevel level : fightLevels) {
                boolean wasCompleted = level.isCompleted();
                level.update(delta, hero, enemies);
                if (level.isBossFight() && level.isCompleted() && !wasCompleted) bossDefeated = true;
                currentLevelState = level.getStateName();
            }

            weapon = hero.getCurrentWeapon();
            weapon.update(delta, hero);
            hintTimer -= delta;
            checkpointNoticeTimer -= delta;
            if (bossDefeated && !hero.isDead()) saveCheckpoint();
            rememberSafeState(delta);
            vibrateOnDamage(delta);
        }

        // Оновлюємо камеру, щоб слідувала за героєм
        // На телефоні кути закривають пальці, тож камера тримає героя ближче до центру
        float lerp = (touch != null ? 4.5f : 2.3f) * delta;
        Vector3 position = camera.position;

        position.x += (hero.getCenterX() - position.x) * lerp;
        position.y += (hero.getCenterY() - position.y) * lerp;

        camera.position.set(position.x, position.y, 0);
        camera.update();

        // Очищаємо екран
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Рендеримо карту
        gameMap.render(camera);

        // Малюємо героя, ворогів, зброю і кулі
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Render chests
        for (Chest chest : chests) {
            if (chest.isVisible()) {
                chest.draw(batch);
            }
        }
        if (touch != null && !gameOver && !plotActive) {
            batch.end();
            renderAim();
            batch.begin();
        }
        if(!gameOver){
            inventory.renderWeapons(batch);
            inventory.renderEffects(batch);
            hero.draw(batch, facingLeft);
            weapon.draw(batch, hero.getCenterX(), hero.getCenterY(), facingLeft);
            for (Bullet b : bullets) {
                b.render(batch);
            }
        }
        for (Enemy e : enemies) e.draw(batch);

        for (FightLevel level : fightLevels) {
            level.drawMeteorStrikes(batch); // метеорит, що вже летить, видно і між хвилями
        }

        batch.end();

        // Рендеримо статичний інтерфейс
        renderUI(delta);

        // Update chests state
        inventory.showChest(chests);
        if (!isPaused && !gameOver && !plotActive) {
            updateInteractions();
        }

        if (touch != null && !isPaused && !gameOver && !plotActive) {
            touch.render(uiBatch, font, countFont, weapon.getCooldown(), MathUtils.clamp(hintTimer, 0, 1));
        }
        if (isPaused) {
            pauseMenu.render();
        }
        renderControlsHint();
        renderCheckpointNotice();
        if (gameOver) {
            restartMenu.render();
        }
        if (plotActive){
            storyScreen.render();
            if (!plotActive) { // діалог щойно закінчився
                storyScreen.dispose();
                storyScreen = null;
            }
        }

        float x = hero.getX();
        float y = hero.getY();
        if (FIRST_PORTAL.contains(x, y)) {
            if (fader != null) fader.startFadeOut(25f);
            hero.setLocation(2378, 4921);
            centerCameraOnHero();
            if (fader != null) fader.startFadeIn(5f);
            hero.setArmor(30);
            hero.setMaxArmor(30);
        }

        if (SECOND_PORTAL.contains(x, y)) {
            if (fader != null) fader.startFadeOut(25f);
            hero.setLocation(566, 10015);
            centerCameraOnHero();
            if (fader != null) fader.startFadeIn(5f);
            hero.setArmor(40);
            hero.setMaxArmor(40);
            hero.setHealth(100);
        }
        fader.update(delta);
        shapeRenderer.setProjectionMatrix(uiBatch.getProjectionMatrix());
        fader.render(shapeRenderer);
    }

    /** Рахує все, що залежить від розміру екрана. */
    private void updateScreenSize() {
        width = Gdx.graphics.getWidth();
        height = Gdx.graphics.getHeight();
        float viewHeight = Ui.isTouch() ? TOUCH_VIEW_HEIGHT : WORLD_VIEW_HEIGHT;
        Vector3 position = new Vector3(camera.position);
        camera.setToOrtho(false, viewHeight * width / height, viewHeight);
        camera.position.set(position);
        camera.update();
        uiBatch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);

        float hud = Ui.isTouch() ? Ui.hudScale() / Ui.scale() * TOUCH_HUD : 1f;
        hudWidth = Ui.width() * hud;
        hudHeight = height * hud;
        hudLeft = Ui.safeLeft();
        hudRight = width - Ui.safeRight();
        hudTop = height - Ui.safeTop();
        barWidth = hudWidth * 8/100f;
        barHeight = hudHeight * 3/100f;
        barMargin = hudHeight * 2/100f;
        effectIconSize = hudHeight * 4/100f;
        effectPadding = hudWidth / 100f;

        if (font != null) font.dispose();
        if (countFont != null) countFont.dispose();
        font = Ui.font("medievalLightFont2.fnt", Ui.scale() * hud);
        font.setColor(Color.WHITE);
        countFont = Ui.font("medievalLightFont1.fnt", Ui.scale() * hud);
        if (touch != null) touch.layout();
    }

    /** Траєкторія удару на підлозі, під героєм і ворогами. */
    private void renderAim() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (touch.isAiming()) {
            if (!weapon.isAttacking()) weapon.drawAim(aimRenderer, hero);
        } else {
            Enemy target = findAutoTarget();
            if (target != null) aimRenderer.targetRing(target);
        }
        shapeRenderer.end();
    }

    /** Найближчий ворог, якого видно на екрані й не затуляє стіна. */
    private Enemy findAutoTarget() {
        Enemy nearest = null;
        float best = Float.MAX_VALUE;
        for (Enemy e : enemies) {
            if (e.isDead() || Math.abs(e.getCenterX() - camera.position.x) > camera.viewportWidth / 2f
                || Math.abs(e.getCenterY() - camera.position.y) > camera.viewportHeight / 2f) continue;
            float distance = e.distanceTo(hero);
            if (distance < best && gameMap.hasLineOfSight(hero.getCenter(), e.getCenter())) {
                nearest = e;
                best = distance;
            }
        }
        return nearest;
    }

    private final PlayerControls.AimAssist aimAssist = new PlayerControls.AimAssist() {
        @Override
        public Vector2 getHeroCenter() {
            return hero.getCenter();
        }

        @Override
        public Vector2 toWorld(float screenX, float screenY) {
            Vector3 point = camera.unproject(new Vector3(screenX, screenY, 0));
            return new Vector2(point.x, point.y);
        }

        @Override
        public Vector2 findTarget() {
            Enemy target = findAutoTarget();
            return target == null ? null : target.getCenter();
        }
    };

    private void vibrateOnDamage(float delta) {
        vibrationPause -= delta;
        if (touch != null && hero.getHealth() < lastHealth && vibrationPause <= 0) {
            Gdx.input.vibrate(35);
            vibrationPause = 0.25f;
        }
        lastHealth = hero.getHealth();
    }

    private void renderUI(float delta) {
        float barX = hudLeft + hudWidth*3/200f;
        float barY = hudTop - hudHeight*18/100f;

        // Малюємо фон бару + іконки
        uiBatch.begin();
        uiBatch.draw(barBackgroundTexture, barX, barY, hudWidth*15/100f, hudHeight*18/100f);
        uiBatch.draw(heartTexture, barX + hudWidth*2/100f, barY + hudHeight*10/100f, hudHeight*4/100f, hudHeight*4/100f);
        uiBatch.draw(shieldTexture, barX + hudWidth*2/100f, barY + hudHeight*9/200f, hudHeight*4/100f, hudHeight*4/100f);
        uiBatch.end();
        // Малюємо бари здоров’я / броні через ShapeRenderer
        drawHeroBars();

        // Малюємо значення HP/Armor поверх барів
        uiBatch.begin();
        drawHeroBarText();
        uiBatch.end();

        // Координати героя
//        drawCoordinates();
        renderHeroEffects();

        // Іконки зброї
        renderWeaponIcons(delta);
        renderEffectIcons(delta);
    }

    private void rememberChestContents() {
        chestWeapons = new Weapon[chests.size()];
        chestEffects = new Effect[chests.size()];
        for (int i = 0; i < chests.size(); i++) {
            chestWeapons[i] = chests.get(i).getWeapon();
            chestEffects[i] = chests.get(i).getEffect();
        }
    }

    private Checkpoint captureState() {
        Checkpoint c = new Checkpoint();
        c.run = run;
        c.heroX = hero.getX();
        c.heroY = hero.getY();
        c.maxArmor = hero.getMaxArmor();
        c.selectedWeapon = selectedWeaponIndex;
        c.completedLevels = new boolean[fightLevels.size()];
        for (int i = 0; i < c.completedLevels.length; i++) c.completedLevels[i] = fightLevels.get(i).isCompleted();
        c.openedChests = new boolean[chests.size()];
        c.emptiedChests = new boolean[chests.size()];
        for (int i = 0; i < chests.size(); i++) {
            Chest chest = chests.get(i);
            c.openedChests[i] = chest.isOpened();
            c.emptiedChests[i] = chest.getWeapon() == null && chest.getEffect() == null;
        }
        c.talkedCharacters = new boolean[characters.size()];
        for (int i = 0; i < c.talkedCharacters.length; i++) c.talkedCharacters[i] = characters.get(i).isTalked();
        c.weaponChests = chestIndices(hero.getWeapons(), chestWeapons);
        c.spellChests = chestIndices(hero.getSpells(), chestEffects);

        return c;
    }

    private void saveCheckpoint() {
        checkpoint = captureState();
        checkpoint.save();
        safeState = null; // усе, що було до боса, вже застаріло
        checkpointNoticeTimer = CHECKPOINT_NOTICE_DURATION;
    }

    /** Поза боєм двічі на секунду запам'ятовує стан: посеред бою зберегтися не можна. */
    private void rememberSafeState(float delta) {
        safeStateTimer -= delta;
        autosaveTimer -= delta;
        if (safeStateTimer > 0 || gameMap.isDoorsClosed() || hero.isDead()) return;
        safeStateTimer = SAFE_STATE_INTERVAL;
        safeState = captureState();
        safeState.suspended = true;
        safeState.health = hero.getHealth();
        safeState.armor = hero.getArmor();
        safeState.respawn = checkpoint;
        // На випадок, коли гра не встигне попрощатися: розрядився телефон чи систему перезавантажили
        if (autosaveTimer <= 0) {
            autosaveTimer = AUTOSAVE_INTERVAL;
            saveSuspended();
        }
    }

    private void saveSuspended() {
        if (gameOver || hero == null || hero.isDead() || safeState == null) return;
        safeState.saveSuspended();
    }

    private static int[] chestIndices(List<?> items, Object[] chestContents) {
        List<Object> contents = Arrays.asList(chestContents);
        return items.stream().mapToInt(contents::indexOf).filter(i -> i >= 0).toArray();
    }

    private void restore(Checkpoint c) {
        if (!c.matches(fightLevels.size(), chests.size(), characters.size())) {
            checkpoint = null; // збереження від іншої версії гри
            return;
        }
        for (int i = 0; i < c.completedLevels.length; i++) {
            if (c.completedLevels[i]) fightLevels.get(i).markCompleted();
        }
        for (int i = 0; i < chests.size(); i++) {
            Chest chest = chests.get(i);
            if (c.openedChests[i]) inventory.openChest(chest);
            if (c.emptiedChests[i]) {
                chest.setWeapon(null);
                chest.setEffect(null);
            }
        }
        for (int i = 0; i < c.talkedCharacters.length; i++) characters.get(i).setTalked(c.talkedCharacters[i]);
        for (int i : c.weaponChests) if (chestWeapons[i] != null) hero.addWeapon(chestWeapons[i]);
        for (int i : c.spellChests) if (chestEffects[i] != null) hero.addSpell(chestEffects[i]);
        if (c.selectedWeapon > 0 && c.selectedWeapon < hero.getWeapons().size()) {
            selectedWeaponIndex = c.selectedWeapon;
            hero.setCurrentWeapon(hero.getWeapons().get(selectedWeaponIndex));
        }
        hero.setMaxArmor(c.maxArmor);
        hero.setArmor(c.suspended ? c.armor : c.maxArmor);
        if (c.suspended) hero.setHealth(c.health);
        hero.setLocation(c.heroX, c.heroY);
        centerCameraOnHero();
    }

    /** Чекпоінт цього проходження або null. */
    public Checkpoint getCheckpoint() {
        return checkpoint;
    }

    private void renderCheckpointNotice() {
        if (checkpointNoticeTimer <= 0 || isPaused || gameOver || plotActive) return;
        font.setColor(1, 1, 1, Math.min(1f, checkpointNoticeTimer));
        layout.setText(font, "Boss defeated. Progress saved");
        uiBatch.begin();
        font.draw(uiBatch, layout, (width - layout.width) / 2f, height * 85 / 100f);
        uiBatch.end();
        font.setColor(Color.WHITE);
    }

    private void centerCameraOnHero() {
        camera.position.set(hero.getCenterX(), hero.getCenterY(), 0);
        camera.update();
    }

    /** Підказка з керуванням: перші секунди гри та завжди на паузі. */
    private void renderControlsHint() {
        if ((hintTimer <= 0 && !isPaused) || gameOver || plotActive) return;
        if (touch != null && !isPaused) return; // під час гри підказки намальовані біля самих стіків
        float alpha = isPaused ? 1f : Math.min(1f, hintTimer);
        font.setColor(1, 1, 1, alpha);
        layout.setText(font, touch != null ? TOUCH_HINT : CONTROLS_HINT);
        uiBatch.begin();
        font.draw(uiBatch, layout, (width - layout.width) / 2f, height * 6 / 100f);
        uiBatch.end();
        font.setColor(Color.WHITE);
    }

    private void renderHeroEffects() {
        List<Effect> effects = hero.getActiveEffects();
        float startX = hudLeft + hudWidth*17/100f;
        float startY = hudTop - hudHeight*7/100f;
        float size = hudWidth*4/100f;
        float padding = width/200f;

        uiBatch.begin();
        for (int i = 0; i < effects.size(); i++) {
            Effect effect = effects.get(i);
            Texture icon = effect.getIcon();
            if (icon != null) {
                float x = startX + i * (size + padding);
                float y = startY;
                uiBatch.draw(icon, x, y, size, size);
            }
        }
        uiBatch.end();
    }

    private void drawCoordinates() {
        uiBatch.begin();
        String posText = String.format("Hero: X=%.1f Y=%.1f", hero.getX(), hero.getY());
        font.draw(uiBatch, posText, 20, 30);
        font.draw(uiBatch, "Level: " + currentLevelState, 20, 55);
        uiBatch.end();
    }

    private void drawHeroBarText() {
        float barX = hudLeft + hudWidth*6/100f;
        float barY = hudTop - hudHeight*8/100f;

        String hpText = hero.getHealth() + " / " + hero.getMaxHealth();
        layout.setText(font, hpText);
        float hpTextX = barX + (barWidth - layout.width) / 2f;
        float hpTextY = barY + barHeight / 2f + layout.height / 2f;
        font.draw(uiBatch, layout, hpTextX, hpTextY);

        float armorY = barY - barHeight - barMargin;
        String armorText = hero.getArmor() + " / " + hero.getMaxArmor();
        layout.setText(font, armorText);
        float armorTextX = barX + (barWidth - layout.width) / 2f;
        float armorTextY = armorY + barHeight / 2f + layout.height / 2f;
        font.draw(uiBatch, layout, armorTextX, armorTextY);
    }

    private void drawHeroBars() {
        float barX = hudLeft + hudWidth*6/100f;
        float barY = hudTop - hudHeight*8/100f;

        float healthPercentage = (float) hero.getHealth() / hero.getMaxHealth();
        float armorPercentage = (float) hero.getArmor() / hero.getMaxArmor();

        shapeRenderer.setProjectionMatrix(uiBatch.getProjectionMatrix()); // Використовуємо screen projection
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Здоров'я
        shapeRenderer.setColor(0.1f, 0.02f, 0.02f, 1);
        shapeRenderer.rect(barX, barY, barWidth, barHeight);
        shapeRenderer.setColor(0.4f, 0.05f, 0.05f, 1);
        shapeRenderer.rect(barX, barY, barWidth * healthPercentage, barHeight);

        // Броня
        float armorY = barY - barHeight - barMargin;
        shapeRenderer.setColor(0.05f, 0.05f, 0.1f, 1);
        shapeRenderer.rect(barX, armorY, barWidth, barHeight);
        shapeRenderer.setColor(0.15f, 0.25f, 0.4f, 1);
        shapeRenderer.rect(barX, armorY, barWidth * armorPercentage, barHeight);

        shapeRenderer.end();
    }

    private void renderWeaponIcons(float delta) {
        List<Weapon> weapons = hero.getWeapons();

        float iconSize = hudHeight*4/100f;
        float frameWidth = iconSize + hudWidth*2/100f;
        float frameHeight = iconSize + hudHeight*8/100f;
        float padding = hudHeight*3/200f;
        int count = weapons.size();
        float totalWidth = count * frameWidth + (count - 1) * padding;

        float right = touch != null ? hudRight - 130 * Ui.hudScale() : hudRight; // у кутку - кнопка паузи
        float startX = right - totalWidth - hudWidth*3/200f;
        float startY = hudTop - frameHeight - hudHeight*5/200f;

        // Оновлюємо таймер
        if (animationTimer > 0f) {
            animationTimer -= delta;
            if (animationTimer < 0f) animationTimer = 0f;
        }

        weaponIconBounds.clear();
        uiBatch.begin();
        for (int i = 0; i < count; i++) {
            Weapon w = weapons.get(i);
            float x = startX + i * (frameWidth + padding);
            float y = startY;

            boolean isSelected = (i == selectedWeaponIndex);
            Texture frameTexture = isSelected ? selectedFrameTexture : defaultFrameTexture;

            // Анімація лише для вибраного
            float scale = 1f;
            if (isSelected && animationTimer > 0f) {
                float progress = 1f - (animationTimer / ANIMATION_DURATION);
                scale = 1f + 0.25f * (float) Math.sin(progress * Math.PI); // пульс
            }

            float scaledWidth = frameWidth * scale;
            float scaledHeight = frameHeight * scale;
            float offsetX = (scaledWidth - frameWidth) / 2f;
            float offsetY = (scaledHeight - frameHeight) / 2f;

            // Малюємо рамку
            uiBatch.draw(frameTexture, x - offsetX, y - offsetY - hudHeight * 5/1080f, scaledWidth, scaledHeight);

            // Іконка — всередині рамки
            float iconX = x + (frameWidth - iconSize) / 2f;
            float iconY = y + (frameHeight - iconSize) / 2f - hudHeight * 5/1080f;
            uiBatch.draw(w.getTexture(), iconX, iconY, iconSize, iconSize);

            // Цифра
            font.setColor(Color.WHITE);
            font.draw(uiBatch, String.valueOf(i + 1), x + hudHeight * 16/1080f, y + frameHeight - hudHeight * 40/1080f);

            weaponIconBounds.add(new Rectangle(x, y, frameWidth, frameHeight));
        }
        uiBatch.end();
        if (touch != null) touch.setWeaponSlots(weaponIconBounds);
    }

    private void renderEffectIcons(float delta) {
        List<Effect> allEffects = hero.getSpells();
        Map<Character, List<Effect>> categorized = new HashMap<>();
        categorized.put('F', new ArrayList<>());
        categorized.put('G', new ArrayList<>());
        categorized.put('H', new ArrayList<>());

        for (Effect e : allEffects) {
            char key = categorizeEffect(e);
            if (categorized.containsKey(key)) {
                categorized.get(key).add(e);
            }
        }

        if (touch != null) { // на телефоні зілля - кнопки під великим пальцем
            for (Map.Entry<Character, List<Effect>> entry : categorized.entrySet()) {
                List<Effect> effects = entry.getValue();
                touch.setSpell(entry.getKey(), effects.isEmpty() ? null : effects.get(0).getTexture(), effects.size());
            }
            return;
        }

        float startX = hudLeft + hudWidth*3/200f;
        float barY = hudTop - hudHeight*15/200f - 2 * barHeight - barMargin;
        float startY = barY - hudHeight*5/100f - effectIconSize;

        uiBatch.begin();
        int index = 0;
        for (char key : new char[]{'F', 'G', 'H'}) {
            List<Effect> effects = categorized.get(key);
            if (effects.isEmpty()) {
                index++;
                continue;
            }

            float x = startX + index * (effectIconSize + effectPadding + hudWidth*7/1000f) + hudWidth*18/1000f;
            float y = startY;

            // Анімація
            float scale = 1f;
            if (effectAnimationTimers.containsKey(key)) {
                float timer = effectAnimationTimers.get(key);
                timer -= delta;
                if (timer <= 0f) {
                    timer = 0f;
                    effectAnimationTimers.remove(key);
                } else {
                    scale = 1f + 0.25f * (float) Math.sin((1 - timer / EFFECT_ANIM_DURATION) * Math.PI);
                    effectAnimationTimers.put(key, timer);
                }
            }

            float scaledWidth = effectIconSize * scale;
            float scaledHeight = effectIconSize * scale;
            float offsetX = (scaledWidth - effectIconSize) / 2f;
            float offsetY = (scaledHeight - effectIconSize) / 2f;

            // Фон
            if (effectBackgroundTexture != null)
                uiBatch.draw(effectBackgroundTexture, x - offsetX - hudWidth*7/1000f, y - offsetY - hudHeight*2/100f, scaledWidth * 1.8f, scaledHeight * 1.8f);

            // Іконка ефекту
            Texture iconTexture = effects.get(0).getTexture();
            uiBatch.draw(iconTexture, x - offsetX, y - offsetY, scaledWidth, scaledHeight);

            // Літера клавіші
            font.setColor(Color.WHITE);
            font.draw(uiBatch, String.valueOf(key), x + hudWidth*7/1000f, y - hudHeight*13/1000f);

            // Кількість ефектів
            countFont.setColor(Color.YELLOW);
            countFont.draw(uiBatch, String.valueOf(effects.size()), x + effectIconSize - hudWidth*4/1000f, y + hudHeight*18/1000f);

            index++;
        }
        uiBatch.end();
    }

    /** Випиває одне зілля: F - регенерація, G - сила, H - швидкість. */
    private void useSpell(char key) {
        for (Effect effect : hero.getSpells()) {
            if (categorizeEffect(effect) != key) continue;
            spellSound.stop();
            spellSound.play();
            hero.addEffect(effect);     // Додаємо у список активних
            hero.consumeEffect(effect); // Видаляємо з запасу
            effectAnimationTimers.put(key, EFFECT_ANIM_DURATION);
            return;
        }
    }

    private char categorizeEffect(Effect effect) {
        String name = effect.getName().toLowerCase();
        if (name.contains("regeneration")) return 'F';
        if (name.contains("power")) return 'G';
        return 'H';
    }

    /** Скриня, її вміст чи співрозмовник поруч: напис над ними і кнопка, що з ними робити. */
    private void updateInteractions() {
        Chest closed = null, content = null;
        for (Chest chest : chests) {
            if (!chest.isOpened()) {
                if (closed == null && inventory.isPlayerNearChest(hero, chest)) closed = chest;
            } else if (content == null && (chest.getWeapon() != null || chest.getEffect() != null)
                && inventory.isPlayerNearContent(hero, chest)) {
                content = chest;
            }
        }
        PlotCharacter speaker = null;
        for (PlotCharacter character : characters) {
            if (!character.isTalked() && character.isPlayerNearCharacter(hero)) {
                speaker = character;
                break;
            }
        }

        String button = null;
        if (closed != null) {
            button = "Open";
            drawWorldLabel(touch != null ? "Chest" : "Enter to open", closed.getX() * 32 + closed.getWidth() / 2f + 9,
                closed.getY() * 32 + closed.getHeight() + 10 - 32);
        } else if (content != null) {
            button = "Take";
            String name = content.getWeapon() != null ? content.getWeapon().getName() : content.getEffect().getName();
            drawWorldLabel(name, content.getX() * 32 + 32 / 2f, content.getY() * 32 - 96 + 9 + 20);
        } else if (speaker != null) {
            button = "Talk";
            if (touch == null) drawWorldLabel("Enter to talk", speaker.getX() * 32 + 32 / 2f, speaker.getY() * 32 + 15);
        }
        if (touch != null) touch.setInteraction(button, button != null && button.equals("Talk"));
        if (button == null || !controls.isInteractPressed()) return;

        if (closed != null) {
            chestSound.play();
            inventory.openChest(closed);
        } else if (content != null) {
            if (content.getWeapon() != null) {
                hero.addWeapon(content.getWeapon());
                content.setWeapon(null);
            } else {
                hero.addSpell(content.getEffect());
                content.setEffect(null);
            }
        } else {
            plotActive = true;
            speaker.setTalked(true);
            storyScreen = new StoryScreen(this, speaker.getScene(), speaker.isEnd());
            storyScreen.show();
        }
    }

    private void drawWorldLabel(String text, float centerX, float y) {
        layout.setText(smallFont, text);
        batch.begin();
        smallFont.draw(batch, layout, centerX - layout.width / 2f, y);
        batch.end();
    }

    private void selectWeapon(int index) {
        List<Weapon> weapons = hero.getWeapons();
        if (index < 0 || index >= weapons.size()) return;
        chooseSound.stop();
        chooseSound.play();
        if (selectedWeaponIndex != index) {
            selectedWeaponIndex = index;
            hero.setCurrentWeapon(weapons.get(index));
            animationTimer = ANIMATION_DURATION; // запускаємо анімацію
        }
    }

    private void removeDeadEnemies() {
        for (int i = enemies.size() - 1; i >= 0; i--) {
            if (enemies.get(i).isDead()) {
                enemies.remove(i);
            }
        }
    }

    private void updateBullets(float delta) {
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet b = bullets.get(i);
            b.update(delta, gameMap, enemies);

            if (b.shouldRemove()) {
                bullets.remove(i);
                continue;
            }

            if (!b.isOpponent()) {
                for (Enemy e : enemies) {
                    if (!e.isDead() && b.getBoundingRectangle().overlaps(e.getBoundingRectangle())) {

                        if (b instanceof MagicBullet magicBullet) {
                            if (!magicBullet.isExploded()) {
                                // Куля зникне сама, коли дограє анімація вибуху; вдруге вона вже не вдарить
                                magicBullet.explode(enemies);
                            }
                        } else {
                            e.takeDamage(b.getWeapon().getDamage());
                            bullets.remove(i);
                        }
                        break;
                    }
                }
            }

            if (b.isOpponent() && b.getBoundingRectangle().overlaps(hero.getBoundingRectangle())) {
                hero.takeDamage(b.getEnemy().getDamage(), b.getEnemy().getArmorIgnore());
                bullets.remove(i);
            }
        }
    }

    private void handleInput(float delta) {
        controls.update(delta, aimAssist);
        selectWeapon(controls.getWeaponSlot());
        weapon = hero.getCurrentWeapon();
        if (controls.getSpell() != 0) useSpell(controls.getSpell());

        Vector2 aim = controls.getAimPoint();
        weapon.updateAngle(aim.x, aim.y, hero.getCenterX(), hero.getCenterY());
        if (!weapon.isAttacking()) facingLeft = hero.getCenterX() + weapon.getWidth() / 2f >= aim.x;
        weapon.setFlip(facingLeft);

        float step = hero.getSpeed() * delta;
        hero.moveWithCollision(controls.getMove().x * step, controls.getMove().y * step, gameMap);

        if (controls.isAttackRequested() && weapon.isReady()) {
            weapon.attack(hero, bullets, enemies);
            controls.attackDone();
        }
    }

    @Override
    public void resize(int width, int height) {
        if (width == this.width && height == this.height || width == 0 || height == 0) return;
        updateScreenSize();
        // Меню розставлені під конкретний розмір, тож простіше зібрати їх наново
        pauseMenu.dispose();
        pauseMenu = new PauseMenu(this);
        if (isPaused) pauseMenu.show();
        restartMenu.dispose();
        restartMenu = new RestartMenu(this);
        if (gameOver) restartMenu.show();
        if (storyScreen != null) {
            storyScreen.dispose();
            storyScreen = storyScreen.copyForNewSize();
            storyScreen.show();
        }
    }

    /** Гру згорнули (Alt+Tab) - ставимо на паузу, щоб героя не з'їли без гравця. */
    @Override
    public void pause() {
        if (!isPaused && !gameOver && !plotActive) {
            isPaused = true;
            pauseMenu.show();
        }
        if (!gameOver) backgroundMusic.pause();
        saveSuspended(); // телефон може закрити гру у фоні без попередження
    }

    @Override
    public void resume() {
        if (!gameOver) backgroundMusic.play();
    }

    @Override
    public void hide() {
        saveSuspended();
    }

    @Override
    public void dispose() {
        batch.dispose();
        uiBatch.dispose();
        shapeRenderer.dispose();
        gameMap.dispose();
        font.dispose();
        if (storyScreen != null) storyScreen.dispose();
        barBackgroundTexture.dispose();
        heartTexture.dispose();
        shieldTexture.dispose();
        pauseMenu.dispose();
        restartMenu.dispose();
        Gdx.input.setInputProcessor(null);
        backgroundMusic.dispose();
        countFont.dispose();
        smallFont.dispose();
        defaultFrameTexture.dispose();
        selectedFrameTexture.dispose();
        effectBackgroundTexture.dispose();
    }

    public void setPaused(boolean paused) {
        isPaused = paused;
    }

    public void setPlotActive(boolean plotActive) {
        this.plotActive = plotActive;
    }
}
