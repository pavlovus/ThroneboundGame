package com.mygdx.darkknight;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

import java.util.HashMap;
import java.util.Map;

public class Assets {
    public static Texture ghost_2Texture;
    public static Texture ghost_3Texture;
    public static Texture healer_2Texture;
    public static Texture healer_3Texture;
    public static Texture long_1Texture;
    public static Texture long_2Texture;
    public static Texture long_3Texture;
    public static Texture mom_1Texture;
    public static Texture mom_2Texture;
    public static Texture mom_3Texture;
    public static Texture short_1Texture;
    public static Texture short_2Texture;
    public static Texture short_3Texture;
    public static Texture shortEnemyTexture;
    public static Texture longEnemyTexture;
    public static Texture ghostEnemyTexture;
    public static Texture turretTopTexture;
    public static Texture turretBaseTexture;
    public static Texture teleporterTexture;
    public static Texture teleportEffectTexture;
    public static Texture meteorTexture;
    public static Texture meteorWarningTexture;
    public static Texture enemyBulletTexture;
    public static Texture turretBulletTexture;
    public static Texture meteorExplosionTexture;
    public static Texture healerEnemyTexture;
    public static Texture healingEffectTexture; // НОВА ТЕКСТУРА ДЛЯ ЕФЕКТУ ЗЦІЛЕННЯ
    public static Texture long1AttackTexture;
    public static Texture long2AttackTexture;

    public static Texture matriarchTexture;

    public static Texture poisonEffectTexture;

    public static Texture butcherTexture;
    public static Texture cleaverTexture;
    public static Texture jesterTexture; // Текстура для боса-блазня
    public static Texture jesterTurretTexture; // Текстура для турелі
    public static Texture queenTexture;
    public static Texture queenBulletTexture;


    public static Texture chestOpenedTexture;
    public static Texture chestClosedTexture;
    public static Texture explosionTexture;
    public static Texture sparkleTexture;
    public static BitmapFont damageFont; // спільний для всіх: раніше кожен ворог вантажив власну копію
    public static Sfx meteorSound;

    private static final String[] SOUNDS = {
        "axe.mp3", "bow_shoot.mp3", "chest1.mp3", "chooseWeapon.mp3", "door.mp3", "fireballWeapon.mp3",
        "hurt.mp3", "mace.mp3", "spell.mp3", "sword.mp3", "wizard.mp3"
    };

    private static boolean loaded = false;

    private static final Map<String, Texture> textures = new HashMap<>();
    private static final Map<String, Sfx> sounds = new HashMap<>();

    /** Текстура з кешу: кожен файл читається з диска один раз за весь запуск. Звільняти її не треба. */
    public static Texture texture(String path) {
        return textures.computeIfAbsent(path, Texture::new);
    }

    /** Біла точка для суцільних заливок. */
    public static Texture pixel() {
        return texture("pixel.png");
    }

    /** Короткий звук з кешу, так само один на весь запуск. */
    public static Sfx sound(String path) {
        return sounds.computeIfAbsent(path, p -> new Sfx(Gdx.audio.newSound(Gdx.files.internal(p))));
    }

    public static void load() {
        if (loaded) return; // після рестарту все вже в пам'яті
        loaded = true;

        chestOpenedTexture = new Texture("sprites/chestOpened.png");
        chestClosedTexture = new Texture("sprites/chestClosed.png");
        explosionTexture = new Texture("sprites/explosion.png");
        sparkleTexture = new Texture("sprites/sparkle.png");
        damageFont = new BitmapFont(Gdx.files.internal("medievalLightFontSmaller.fnt"));
        meteorSound = sound("fireball.mp3");
        // Android готує звук у фоні: якщо не почати заздалегідь, перший удар буде німим
        for (String path : SOUNDS) sound(path);

        ghost_2Texture = new Texture("sprites/ghost_2.png");
        ghost_3Texture = new Texture("sprites/ghost_3.png");
        healer_2Texture = new Texture("sprites/healer_2.png");
        healer_3Texture = new Texture("sprites/healer_3.png");
        long_1Texture = new Texture("sprites/long_1.png");
        long_2Texture = new Texture("sprites/long_2.png");
        long_3Texture = new Texture("sprites/long_3.png");
        mom_1Texture = new Texture("sprites/mom_1.png");
        mom_2Texture = new Texture("sprites/mom_2.png");
        mom_3Texture = new Texture("sprites/mom_3.png");
        short_1Texture = new Texture("sprites/short_1.png");
        short_2Texture = new Texture("sprites/short_2.png");
        short_3Texture = new Texture("sprites/short_3.png");
        shortEnemyTexture = new Texture("sprites/short1.png");
        longEnemyTexture = new Texture("sprites/long1.png");
        ghostEnemyTexture = new Texture("sprites/spec1.png");
        turretTopTexture = new Texture("sprites/turret_top.png");
        turretBaseTexture = new Texture("sprites/turret_base.png");
        teleporterTexture = new Texture("sprites/teleporter.png");
        teleportEffectTexture = new Texture("sprites/teleport_effect.png");
        meteorTexture = new Texture("sprites/meteor.png");
        meteorWarningTexture = new Texture("sprites/warning.png");
        meteorExplosionTexture = new Texture("sprites/meteor_explosion.png");

        jesterTexture = new Texture("sprites/boss_2.png");
        jesterTurretTexture = new Texture("sprites/boss_2_turret.png");

        matriarchTexture = new Texture("sprites/matriarch.png");

        butcherTexture = new Texture("sprites/boss_1.png"); // Ваша текстура м'ясника
        cleaverTexture = new Texture("sprites/boss_1_weapon.png"); // Ваша текстура тесака

        queenTexture = new Texture("sprites/queen.png");
        queenBulletTexture = new Texture("sprites/bullet_3.png");

        enemyBulletTexture = new Texture("sprites/arrow.png");
        turretBulletTexture = new Texture("sprites/turret_bullet.png");

        poisonEffectTexture = new Texture("poison.png");

        healerEnemyTexture = new Texture("sprites/healer.png");
        healingEffectTexture = new Texture("sprites/healing_effect.png"); // ЗАВАНТАЖЕННЯ НОВОЇ ТЕКСТУРИ

        long1AttackTexture = new Texture("sprites/long1_attack.png");
        long2AttackTexture = new Texture("sprites/long2_attack.png");
    }

    public static void dispose() {
        if (!loaded) return;
        loaded = false;
        chestOpenedTexture.dispose();
        chestClosedTexture.dispose();
        explosionTexture.dispose();
        sparkleTexture.dispose();
        damageFont.dispose();
        textures.values().forEach(Texture::dispose);
        textures.clear();
        sounds.values().forEach(Sfx::dispose);
        sounds.clear();

        shortEnemyTexture.dispose();
        longEnemyTexture.dispose();
        ghostEnemyTexture.dispose();
        turretTopTexture.dispose();
        turretBaseTexture.dispose();
        teleporterTexture.dispose();
        teleportEffectTexture.dispose();
        meteorTexture.dispose();
        meteorWarningTexture.dispose();
        meteorExplosionTexture.dispose();

        if (matriarchTexture != null) matriarchTexture.dispose();
        if (butcherTexture != null) butcherTexture.dispose();
        if (cleaverTexture != null) cleaverTexture.dispose();

        enemyBulletTexture.dispose();
        turretBulletTexture.dispose();

        poisonEffectTexture.dispose();
        healerEnemyTexture.dispose();
        healingEffectTexture.dispose();

        jesterTexture.dispose();
        jesterTurretTexture.dispose();

        queenTexture.dispose();

        if (long1AttackTexture != null) long1AttackTexture.dispose();
        if (long2AttackTexture != null) long2AttackTexture.dispose();
    }
}
