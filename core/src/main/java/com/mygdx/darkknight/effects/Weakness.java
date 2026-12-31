package com.mygdx.darkknight.effects;

import com.mygdx.darkknight.Assets;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.mygdx.darkknight.Hero;
import com.mygdx.darkknight.weapons.Weapon;

public class Weakness extends Effect {
    private int damageDebuff;
    private boolean applied = false;
    private Weapon weapon; // бонус знімаємо з тієї ж зброї, на яку наклали

    public Weakness(float duration, int damageDebuff, Texture texture) {
        super(duration, texture, "Weakness");
        this.damageDebuff = damageDebuff;
    }

    public Weakness(float duration) {
        super(duration, Assets.texture("weakness.png"), "Weakness");
        this.damageDebuff = 1;
    }

    @Override
    protected void apply(Hero hero, float deltaTime) {
        if (!applied) {
            weapon = hero.getCurrentWeapon();
            weapon.addDamageBonus(-damageDebuff);  // зменшити шкоду
            applied = true;
        }
    }

    @Override
    protected void end(Hero hero) {
        if (applied) {
            weapon.addDamageBonus(damageDebuff);  // відновити шкоду
            applied = false;
        }
    }
}

