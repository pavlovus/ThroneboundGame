package com.mygdx.darkknight.weapons;

import com.mygdx.darkknight.Assets;
import com.badlogic.gdx.Gdx;
import com.mygdx.darkknight.Sfx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mygdx.darkknight.Bullet;
import com.mygdx.darkknight.Hero;
import com.mygdx.darkknight.MagicBullet;
import com.mygdx.darkknight.enemies.Enemy;

import java.util.List;

public class WizardWeapon extends Weapon {
    private static final float SPARK_SPEED = 600f;
    private static final float SPARK_LIFE = 0.5f;
    private static final float BLAST_SIZE = 32f;
    private static final float[] SPREAD = {7.5f, -7.5f, 22.5f, -22.5f};
    private Texture bulletTexture;
    private float cooldownTime = 0;
    private final float cooldownDuration = 0.7f;
    private Sfx sound;

    public WizardWeapon(String texturePath, int damage, int width, int height, String bulletTexturePath) {
        super(texturePath, damage, width, height);
        bulletTexture = Assets.texture(bulletTexturePath);
        sound = Assets.sound("wizard.mp3");
        this.setName("Staff of wisdom");
    }

    public void draw(SpriteBatch batch, float centerX, float centerY, boolean flip) {
        batch.draw(
            getTexture(), flip ? centerX - getWidth()*7/8f  : centerX - getWidth()/8f, centerY - getHeight() /2f,
            getWidth() / 2f, getHeight() / 2f,
            getWidth(), getHeight(),
            1, 1,
            45f,
            0, 0,
            getTexture().getWidth(), getTexture().getHeight(),
            false, false
        );
    }

    public void update(float deltaTime, Hero hero){
        if (cooldownTime > 0)  cooldownTime -= deltaTime;
    }

    // Снаряди вилітають з кінчика посоха, тож і цілимося звідти (як у MagicWeapon)
    @Override
    public void updateAngle(float mouseX, float mouseY, float heroX, float heroY) {
        super.updateAngle(mouseX - 16, mouseY - 16, heroX, heroY);
    }

    public void attack(Hero hero, List<Bullet> bullets, List<Enemy> enemies) {
        if (cooldownTime <= 0) {
            sound.stop();
            sound.play();
            float weaponAngle = getAngle();
            float gunX = hero.getCenterX() + getWidth()/2;
            float gunY = hero.getCenterY() + getHeight() /2;
            for (float offset : SPREAD) {
                bullets.add(new MagicBullet(gunX, gunY, weaponAngle + offset, bulletTexture, Assets.sparkleTexture,
                    false, 8, 8, SPARK_SPEED, SPARK_LIFE, BLAST_SIZE, this));
            }
            cooldownTime = cooldownDuration;
        }
    }

    @Override
    public void drawAim(AimRenderer aim, Hero hero) {
        for (float offset : SPREAD) {
            aim.lane(hero.getCenterX() + getWidth() / 2, hero.getCenterY() + getHeight() / 2, getAngle() + offset,
                8, 8, SPARK_SPEED, SPARK_SPEED * SPARK_LIFE, BLAST_SIZE);
        }
    }

    @Override
    public boolean isReady() {
        return cooldownTime <= 0;
    }

    @Override
    public float getCooldown() {
        return Math.max(0, cooldownTime / cooldownDuration);
    }
}
