package com.mygdx.darkknight.weapons;

import com.mygdx.darkknight.Assets;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Polygon;
import com.mygdx.darkknight.Bullet;
import com.mygdx.darkknight.Hero;
import com.mygdx.darkknight.enemies.Enemy;

import java.util.List;

public abstract class Weapon {
    private Texture texture;
    private int damage;
    private float angle = 0;
    private final int width, height;
    private String name;
    private int bonusDamage = 0;
    /** Герой дивиться ліворуч. Ставиться до удару, бо від цього залежить напрям помаху. */
    protected boolean flip;

    public Weapon(String texturePath, int damage, int width, int height) {
        texture = Assets.texture(texturePath);
        this.damage = damage;
        this.width = width;
        this.height = height;
    }

    public abstract void draw(SpriteBatch batch, float centerX, float centerY, boolean flip);
    public abstract void attack(Hero hero, List<Bullet> bullets, List<Enemy> enemies);
    public abstract void update(float deltaTime, Hero hero);

    /** Показує, куди влучить удар під поточним кутом (сенсорне прицілювання). */
    public abstract void drawAim(AimRenderer aim, Hero hero);

    /** Чи почнеться атака одразу, якщо вдарити зараз. */
    public boolean isReady() {
        return !isAttacking();
    }

    /** Триває помах: повертати героя в інший бік посеред нього не можна. */
    public boolean isAttacking() {
        return false;
    }

    /** Скільки ще перезаряджатися: 1 - щойно вдарили, 0 - готова. */
    public float getCooldown() {
        return 0;
    }

    public void setFlip(boolean flip) {
        this.flip = flip;
    }

    /**
     * Квадрат леза, що обертається навколо руки. Для лівого боку він дзеркальний, як і сама картинка,
     * тож помах накриває однакову зону з обох боків.
     */
    protected Polygon bladeBounds(float centerX, float centerY) {
        float side = flip ? -height : height;
        Polygon blade = new Polygon(new float[]{0, 0, width, 0, width, side, 0, side});
        blade.setPosition(centerX, centerY - height / 3f);
        blade.setOrigin(0, 0);
        blade.setRotation(angle);
        return blade;
    }

    /** Найдальша точка леза від руки. */
    protected float bladeReach() {
        return (float) Math.hypot(width, height);
    }

    public void updateAngle(float mouseX, float mouseY, float heroX, float heroY) {
        if (!(this instanceof AxeWeapon)) {
            float dx = mouseX - heroX;
            float dy = mouseY - heroY;
            angle = (float) Math.toDegrees(Math.atan2(dy, dx));
        }
    }

    public void addDamageBonus(int bonus) {
        bonusDamage += bonus;
    }

    public float getAngle() {
        return angle;
    }

    public void setAngle(float angle) {
        this.angle = angle;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getDamage() {
        return Math.max(1, damage + bonusDamage);
    }

    public void setDamage(int damage) {this.damage = damage;}

    public Texture getTexture(){ return texture;}

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

