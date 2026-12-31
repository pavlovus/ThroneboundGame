package com.mygdx.darkknight.effects;

import com.mygdx.darkknight.Assets;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.mygdx.darkknight.Hero;
import com.mygdx.darkknight.weapons.Weapon;

public class Power extends Effect {
    private int damageBoost;
    private boolean applied = false;
    private Weapon weapon; // бонус знімаємо з тієї ж зброї, на яку наклали

    public Power(float duration, int damageBoost, Texture icon) {
        super(duration, icon, "Power");
        super.texture = Assets.texture("sprites/power.png");
        this.damageBoost = damageBoost;
    }

    @Override
    protected void apply(Hero hero, float deltaTime) {
        if (!applied) {
            weapon = hero.getCurrentWeapon();
            weapon.addDamageBonus(damageBoost);
            applied = true;
        }
    }

    @Override
    protected void end(Hero hero) {
        weapon.addDamageBonus(-damageBoost);
        applied = false;
    }
}
