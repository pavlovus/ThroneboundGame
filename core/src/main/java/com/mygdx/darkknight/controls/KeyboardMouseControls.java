package com.mygdx.darkknight.controls;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;

public class KeyboardMouseControls implements PlayerControls {
    private static final char[] SPELL_KEYS = {'F', 'G', 'H'};
    private static final int WEAPON_KEYS = 9;

    private final Vector2 move = new Vector2();
    private final Vector2 aimPoint = new Vector2();

    @Override
    public void update(float delta, AimAssist aimAssist) {
        move.setZero();
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.DPAD_UP)) move.y += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DPAD_DOWN)) move.y -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.DPAD_LEFT)) move.x -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.DPAD_RIGHT)) move.x += 1;
        move.nor(); // по діагоналі не швидше
        aimPoint.set(aimAssist.toWorld(Gdx.input.getX(), Gdx.input.getY()));
    }

    @Override
    public Vector2 getMove() {
        return move;
    }

    @Override
    public Vector2 getAimPoint() {
        return aimPoint;
    }

    @Override
    public boolean isAttackRequested() {
        return Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
    }

    @Override
    public void attackDone() {
    }

    @Override
    public int getWeaponSlot() {
        for (int i = 0; i < WEAPON_KEYS; i++) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)) return i;
        }
        return -1;
    }

    @Override
    public char getSpell() {
        for (char key : SPELL_KEYS) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.valueOf(String.valueOf(key)))) return key;
        }
        return 0;
    }

    @Override
    public boolean isInteractPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
    }

    @Override
    public boolean isPausePressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
    }

    @Override
    public void reset() {
        move.setZero();
    }
}
