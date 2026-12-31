package com.mygdx.darkknight.weapons;

import com.mygdx.darkknight.Assets;
import com.badlogic.gdx.Gdx;
import com.mygdx.darkknight.Sfx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mygdx.darkknight.Bullet;
import com.mygdx.darkknight.Hero;
import com.mygdx.darkknight.enemies.Enemy;

import java.util.List;

public class BowWeapon extends Weapon {
    private static final float ARROW_SPEED = 500f;
    private static final float AIM_LENGTH = 1200f; // стріла летить до стіни, лінії досить до краю екрана
    private Texture bulletTexture;
    private Sfx sound;

    public BowWeapon(String texturePath, int damage, int width, int height, String bulletTexturePath) {
        super(texturePath, damage, width, height);
        sound = Assets.sound("bow_shoot.mp3");
        bulletTexture = Assets.texture(bulletTexturePath);
        this.setName("Starbeam Bow");
    }

    public void draw(SpriteBatch batch, float centerX, float centerY, boolean flip) {
        batch.draw(
            getTexture(),
            flip ? centerX - getWidth() : centerX, centerY - getHeight() /2f,
            getWidth() / 2f, getHeight() / 2f,
            getWidth(), getHeight(),
            1, 1,
            getAngle(),
            0, 0,
            getTexture().getWidth(), getTexture().getHeight(),
            false, flip
        );
    }

    public void update(float deltaTime, Hero hero){}

    public void attack(Hero hero, List<Bullet> bullets, List<Enemy> enemies){
        sound.stop();
        sound.play();
        float weaponAngle = getAngle();
        float gunX = hero.getCenterX();
        float gunY = hero.getCenterY();
        bullets.add(new Bullet(gunX, gunY, weaponAngle, bulletTexture,false, 30, 20, ARROW_SPEED, this));
    }

    @Override
    public void drawAim(AimRenderer aim, Hero hero) {
        aim.lane(hero.getCenterX(), hero.getCenterY(), getAngle(), 30, 20, ARROW_SPEED, AIM_LENGTH, 0);
    }
}
