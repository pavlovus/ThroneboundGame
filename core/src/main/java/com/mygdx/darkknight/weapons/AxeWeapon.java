package com.mygdx.darkknight.weapons;

import com.mygdx.darkknight.Assets;
import com.badlogic.gdx.Gdx;
import com.mygdx.darkknight.Sfx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.mygdx.darkknight.Bullet;
import com.mygdx.darkknight.Hero;
import com.mygdx.darkknight.enemies.Enemy;

import java.util.ArrayList;
import java.util.List;

public class AxeWeapon extends Weapon {
    private boolean attacking = false;
    private float attackTime = 0;
    private final float attackDuration = 0.25f; // у секундах
    private float startAngle;
    private float targetAngle;
    private List<Enemy> enemies;
    private Hero hero;
    private Polygon bounds;
    private float cooldownTime = 0;
    private final float cooldownDuration = 1f;
    private final List<Enemy> damagedEnemies = new ArrayList<>();
    private Sfx sound;
    private boolean soundPlayed = false;

    private final float fixedStartAngle = 45f;

    public AxeWeapon(String texturePath, int damage, int width, int height) {
        super(texturePath, damage, width, height);
        sound = Assets.sound("axe.mp3");
        setAngle(fixedStartAngle);
        this.setName("Axe of Divine Wrath");
    }

    public void draw(SpriteBatch batch, float centerX, float centerY, boolean flip) {
        batch.draw(
            getTexture(),
            flip ? centerX - getWidth()/3f : centerX + getWidth()/3f, centerY - getHeight() / 3f,
            0, 0,
            getWidth(), getHeight(),
            1, 1,
            attacking ? getAngle() : 45f,
            0, 0,
            getTexture().getWidth(), getTexture().getHeight(),
            false, false
        );

        bounds = bladeBounds(centerX, centerY);
    }

    @Override
    public void update(float deltaTime, Hero hero) {
        if (cooldownTime > 0) {
            cooldownTime -= deltaTime;
        }

        if (!soundPlayed && attackTime > 0) {
            soundPlayed = true;
            sound.stop();
            sound.play();
        }

        if (!attacking || cooldownTime > 0) return;

        attackTime += deltaTime;
        float progress = Math.min(attackTime / attackDuration, 1f);
        float newAngle = startAngle + (targetAngle - startAngle) * progress;
        setAngle(newAngle);

        for (Enemy e : enemies) {
            if (bounds != null && Intersector.overlapConvexPolygons(bounds, e.getBoundingPolygon())) {
                if (!damagedEnemies.contains(e)) {
                    e.takeDamage(getDamage());
                    damagedEnemies.add(e);
                }
            }
        }

        if (progress >= 1f) {
            attacking = false;
            cooldownTime = cooldownDuration;
            setAngle(fixedStartAngle); // повернути до стартового кута після атаки
            soundPlayed = false;
        }
    }

    public void attack(Hero hero, List<Bullet> bullets, List<Enemy> enemies) {
        if (!isAttacking()) {
            startAttack(hero, enemies);
        }
    }

    public void startAttack(Hero hero, List<Enemy> enemies) {
        this.attacking = true;
        this.attackTime = 0;
        this.enemies = enemies;
        this.hero = hero;
        damagedEnemies.clear();
        this.startAngle = fixedStartAngle;
        this.targetAngle = fixedStartAngle - 360f;
        setAngle(fixedStartAngle);
    }

    @Override
    public boolean isAttacking() {
        return attacking;
    }

    public Polygon getBounds() {
        return bounds;
    }

    @Override
    public void drawAim(AimRenderer aim, Hero hero) {
        aim.sector(hero.getCenterX(), hero.getCenterY() - getHeight() / 3f, 0, 360, bladeReach());
    }

    @Override
    public float getCooldown() {
        return Math.max(0, cooldownTime / cooldownDuration);
    }
}
