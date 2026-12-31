package com.mygdx.darkknight.controls;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.mygdx.darkknight.Assets;
import com.mygdx.darkknight.Ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Два стіки й кнопки.
 * Лівий стік - рух. Правий: потягнути - видно, куди полетить удар, відпустити - вдарити,
 * повернути в центр - передумати. Короткий дотик б'є найближчого ворога, утримання повторює такі удари.
 */
public class TouchControls extends InputAdapter implements PlayerControls {
    private static final int NONE = -1;
    /** Частка радіуса стіка, з якої починається рух чи прицілювання. */
    private static final float MOVE_DEAD_ZONE = 0.14f;
    private static final float FULL_SPEED_AT = 0.6f;
    private static final float AIM_START = 0.3f;
    private static final float AIM_CANCEL = 0.22f;
    /** Скільки тримати палець на місці, щоб удари повторювалися. */
    private static final float AUTO_FIRE_DELAY = 0.28f;
    private static final float AUTO_FIRE_INTERVAL = 0.2f;
    /** Скільки удар чекає на перезарядку зброї, перш ніж про нього забути. */
    private static final float ATTACK_BUFFER = 0.4f;
    /** Скільки герой ще дивиться туди, куди вдарив. */
    private static final float AIM_HOLD = 0.35f;
    private static final float FAR = 1000f;
    private static final float PRESS_FLASH = 0.15f;

    private final Stick moveStick = new Stick();
    private final Stick attackStick = new Stick();
    private final List<Button> buttons = new ArrayList<>();
    private final Button pauseButton = new Button("touch/pause.png");
    private final Button interactButton = new Button("touch/open.png");
    private final Button[] spellButtons = {new Button(null), new Button(null), new Button(null)};
    private static final char[] SPELL_KEYS = {'F', 'G', 'H'};
    private List<Rectangle> weaponSlots = new ArrayList<>();
    private String interactLabel;

    private final Vector2 move = new Vector2();
    private final Vector2 aimPoint = new Vector2();
    private final Vector2 facing = new Vector2(1, 0);
    private boolean aiming;         // палець відтягнуто, видно траєкторію
    private boolean aimCancelled;   // відтягнули й повернули в центр
    private float attackHeldTime;
    private float autoFireTimer;
    private float attackBuffer;     // > 0 - удар замовлено
    private boolean autoAim;        // замовлений удар сам шукає ворога
    private float aimHold;

    private boolean pausePending, interactPending;
    private char spellPending;
    private int weaponPending = NONE;
    private boolean interact;
    private char spell;
    private int weaponSlot = NONE;

    private int screenWidth, screenHeight;
    private float unit = 1;
    private float stickRadius;
    private final GlyphLayout layout = new GlyphLayout();

    public TouchControls() {
        buttons.add(pauseButton);
        buttons.add(interactButton);
        for (Button button : spellButtons) buttons.add(button);
        pauseButton.visible = true;
        layout();
    }

    /** Розставляє все під розмір екрана й виріз камери. */
    public void layout() {
        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();
        unit = Ui.hudScale();
        stickRadius = 150 * unit;
        float left = Ui.safeLeft(), right = screenWidth - Ui.safeRight(), bottom = Ui.safeBottom();
        moveStick.home.set(left + 270 * unit, bottom + 250 * unit);
        attackStick.home.set(right - 300 * unit, bottom + 260 * unit);
        reset();

        placeAround(spellButtons[0], 180, 62);
        placeAround(spellButtons[1], 141, 62);
        placeAround(spellButtons[2], 102, 62);
        placeAround(interactButton, 54, 80);
        pauseButton.set(right - 70 * unit, screenHeight - Ui.safeTop() - 121 * unit, 52 * unit); // врівень зі зброєю
    }

    private void placeAround(Button button, float angle, float radius) {
        float distance = 300 * unit;
        button.set(attackStick.home.x + MathUtils.cosDeg(angle) * distance,
            attackStick.home.y + MathUtils.sinDeg(angle) * distance, radius * unit);
    }

    // ---- що зараз на екрані (каже гра)

    public void setWeaponSlots(List<Rectangle> bounds) {
        weaponSlots = bounds;
    }

    public void setSpell(char key, Texture icon, int count) {
        for (int i = 0; i < SPELL_KEYS.length; i++) {
            if (SPELL_KEYS[i] != key) continue;
            spellButtons[i].visible = count > 0;
            spellButtons[i].icon = icon;
            spellButtons[i].count = count;
        }
    }

    /** @param label напис над кнопкою взаємодії або null, якщо поруч нічого немає */
    public void setInteraction(String label, boolean talk) {
        interactLabel = label;
        interactButton.visible = label != null;
        interactButton.icon = Assets.texture(talk ? "touch/talk.png" : "touch/open.png");
    }

    /** Чи показувати траєкторію. */
    public boolean isAiming() {
        return aiming;
    }

    public boolean isMoving() {
        return !move.isZero();
    }

    // ---- PlayerControls

    @Override
    public void update(float delta, AimAssist aimAssist) {
        weaponSlot = weaponPending;
        spell = spellPending;
        interact = interactPending;
        weaponPending = NONE;
        spellPending = 0;
        interactPending = false;
        for (Button button : buttons) button.flash = Math.max(0, button.flash - delta);

        updateMove();

        aimHold -= delta;
        attackBuffer -= delta;
        if (attackStick.pointer != NONE && !aiming && !aimCancelled) {
            attackHeldTime += delta;
            autoFireTimer -= delta;
            if (attackHeldTime >= AUTO_FIRE_DELAY && autoFireTimer <= 0) {
                autoFireTimer = AUTO_FIRE_INTERVAL;
                requestAttack(true);
            }
        }

        Vector2 hero = aimAssist.getHeroCenter();
        if (aiming) {
            facing.set(attackStick.value).nor();
        } else if (attackBuffer > 0 && autoAim) {
            Vector2 target = aimAssist.findTarget();
            if (target != null) {
                facing.set(target).sub(hero).nor();
                aimHold = AIM_HOLD;
                aimPoint.set(target); // точно в центр ворога, хоч би звідки вилітав снаряд
                return;
            }
        } else if (aimHold <= 0 && attackBuffer <= 0 && !move.isZero()) {
            facing.set(move).nor();
        }
        aimPoint.set(facing).scl(FAR).add(hero);
    }

    private void updateMove() {
        float length = moveStick.value.len();
        if (length < MOVE_DEAD_ZONE) {
            move.setZero();
        } else {
            float strength = MathUtils.clamp((length - MOVE_DEAD_ZONE) / (FULL_SPEED_AT - MOVE_DEAD_ZONE), 0.25f, 1f);
            move.set(moveStick.value).nor().scl(strength);
        }
    }

    private void requestAttack(boolean auto) {
        attackBuffer = ATTACK_BUFFER;
        autoAim = auto;
        aimHold = AIM_HOLD;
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
        return attackBuffer > 0;
    }

    @Override
    public void attackDone() {
        attackBuffer = 0;
        aimHold = AIM_HOLD;
    }

    @Override
    public int getWeaponSlot() {
        return weaponSlot;
    }

    @Override
    public char getSpell() {
        return spell;
    }

    @Override
    public boolean isInteractPressed() {
        return interact;
    }

    @Override
    public boolean isPausePressed() {
        boolean pressed = pausePending || Gdx.input.isKeyJustPressed(Input.Keys.BACK)
            || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
        pausePending = false;
        return pressed;
    }

    @Override
    public void reset() {
        moveStick.release();
        attackStick.release();
        move.setZero();
        aiming = false;
        aimCancelled = false;
        attackBuffer = 0;
        aimHold = 0;
        pausePending = interactPending = interact = false;
        spellPending = spell = 0;
        weaponPending = weaponSlot = NONE;
    }

    // ---- дотики

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int mouseButton) {
        float x = screenX, y = screenHeight - screenY;

        for (int i = 0; i < weaponSlots.size(); i++) {
            // Слоти невеликі, тож зона дотику трохи більша за намальовану рамку
            Rectangle slot = weaponSlots.get(i);
            float marginX = 9 * unit, marginY = 28 * unit;
            if (x > slot.x - marginX && x < slot.x + slot.width + marginX
                && y > slot.y - marginY && y < slot.y + slot.height + marginY) {
                weaponPending = i;
                return true;
            }
        }
        Button pressed = findButton(x, y);
        if (pressed != null) {
            press(pressed);
            return true;
        }

        if (x < screenWidth * 0.45f) {
            if (moveStick.pointer == NONE) moveStick.grab(pointer, x, y);
        } else if (attackStick.pointer == NONE) {
            attackStick.grab(pointer, x, y);
            aiming = false;
            aimCancelled = false;
            attackHeldTime = 0;
            autoFireTimer = 0;
        }
        return true;
    }

    private Button findButton(float x, float y) {
        Button nearest = null;
        float best = Float.MAX_VALUE;
        for (Button button : buttons) {
            float distance = Vector2.dst(x, y, button.x, button.y);
            // Влучати можна трохи повз намальований край: на ходу палець неточний
            if (button.visible && distance < button.radius + 18 * unit && distance < best) {
                nearest = button;
                best = distance;
            }
        }
        return nearest;
    }

    private void press(Button button) {
        button.flash = PRESS_FLASH;
        if (button == pauseButton) pausePending = true;
        else if (button == interactButton) interactPending = true;
        else for (int i = 0; i < spellButtons.length; i++) if (button == spellButtons[i]) spellPending = SPELL_KEYS[i];
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        float x = screenX, y = screenHeight - screenY;
        if (pointer == moveStick.pointer) {
            moveStick.drag(x, y, true);
        } else if (pointer == attackStick.pointer) {
            attackStick.drag(x, y, false);
            float length = attackStick.value.len();
            if (!aiming && length > AIM_START) {
                aiming = true;
                aimCancelled = false;
            } else if (aiming && length < AIM_CANCEL) {
                aiming = false;
                aimCancelled = true;
            }
        } else if (moveStick.pointer == NONE && x < screenWidth * 0.45f && Gdx.input.isTouched(pointer)) {
            // Палець поклали ще під час завантаження або паузи: рух починається без повторного дотику
            moveStick.grab(pointer, x, y);
        }
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int mouseButton) {
        if (pointer == moveStick.pointer) {
            moveStick.release();
        } else if (pointer == attackStick.pointer) {
            if (aiming) {
                facing.set(attackStick.value).nor();
                requestAttack(false);
            } else if (!aimCancelled && attackHeldTime < AUTO_FIRE_DELAY) {
                requestAttack(true);
            }
            attackStick.release();
            aiming = false;
            aimCancelled = false;
        }
        return true;
    }

    /** Систему щось відволікло (дзвінок, шторка): удар не випускаємо. */
    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int mouseButton) {
        if (pointer == moveStick.pointer) moveStick.release();
        if (pointer == attackStick.pointer) {
            attackStick.release();
            aiming = false;
        }
        return true;
    }

    // ---- малювання

    /**
     * @param cooldown скільки ще перезаряджається зброя, від 1 до 0
     * @param hint     видимість підказок біля стіків, від 0 до 1
     */
    public void render(SpriteBatch batch, BitmapFont font, BitmapFont countFont, float cooldown, float hint) {
        batch.begin();
        drawStick(batch, moveStick, "touch/move.png", 1f);
        drawStick(batch, attackStick, "touch/attack.png", 1f - 0.65f * cooldown);

        for (Button button : buttons) {
            if (!button.visible) continue;
            float size = button.radius * 2 * (1 + 0.12f * button.flash / PRESS_FLASH);
            // Під час прицілювання зілля поруч зі стіком не мають закривати огляд
            boolean nearThumb = attackStick.pointer != NONE && button != pauseButton && button != interactButton;
            float alpha = nearThumb ? 0.25f : button == pauseButton ? 0.75f : 0.95f;
            batch.setColor(1, 1, 1, alpha);
            drawCentered(batch, Assets.texture("touch/stickBase.png"), button.x, button.y, size * 1.12f);
            if (button.icon != null) drawCentered(batch, button.icon, button.x, button.y, size * 0.6f);
            if (button.count > 1 && !nearThumb) {
                countFont.setColor(Color.YELLOW);
                countFont.draw(batch, String.valueOf(button.count), button.x + button.radius * 0.45f, button.y - button.radius * 0.3f);
            }
        }
        batch.setColor(Color.WHITE);

        if (interactButton.visible) {
            label(batch, font, interactLabel, interactButton.x, interactButton.y + interactButton.radius + 42 * unit, 1);
        }
        if (hint > 0) {
            label(batch, font, "Move", moveStick.home.x, moveStick.home.y + stickRadius + 60 * unit, hint);
            label(batch, font, "Drag - aim, release - attack", attackStick.home.x, attackStick.home.y - stickRadius - 22 * unit, hint);
            label(batch, font, "Tap - quick attack", attackStick.home.x, attackStick.home.y - stickRadius - 62 * unit, hint);
        }
        batch.end();
    }

    private void drawStick(SpriteBatch batch, Stick stick, String icon, float brightness) {
        boolean held = stick.pointer != NONE;
        Vector2 base = held ? stick.origin : stick.home;
        float alpha = held ? 0.8f : 0.45f;
        batch.setColor(1, 1, 1, alpha);
        drawCentered(batch, Assets.texture("touch/stickBase.png"), base.x, base.y, stickRadius * 2.25f);
        float knobX = base.x + stick.value.x * stickRadius, knobY = base.y + stick.value.y * stickRadius;
        batch.setColor(brightness, brightness, brightness, held ? 1f : 0.7f);
        drawCentered(batch, Assets.texture("touch/stickKnob.png"), knobX, knobY, stickRadius);
        drawCentered(batch, Assets.texture(icon), knobX, knobY, stickRadius * 0.62f);
        batch.setColor(Color.WHITE);
    }

    private static void drawCentered(SpriteBatch batch, Texture texture, float x, float y, float size) {
        batch.draw(texture, x - size / 2f, y - size / 2f, size, size);
    }

    private void label(SpriteBatch batch, BitmapFont font, String text, float x, float y, float alpha) {
        font.setColor(1, 1, 1, alpha);
        layout.setText(font, text);
        float left = Math.min(x - layout.width / 2f, screenWidth - Ui.safeRight() - layout.width - 12 * unit);
        font.draw(batch, layout, left, y);
        font.setColor(Color.WHITE);
    }

    private final class Stick {
        final Vector2 home = new Vector2();
        final Vector2 origin = new Vector2();
        final Vector2 value = new Vector2(); // відхилення, довжина до 1
        int pointer = NONE;

        /** Стік з'являється під пальцем, тож шукати його очима не треба. */
        void grab(int pointer, float x, float y) {
            this.pointer = pointer;
            origin.set(x, y);
            value.setZero();
        }

        void drag(float x, float y, boolean follow) {
            value.set(x, y).sub(origin).scl(1 / stickRadius);
            float length = value.len();
            if (length > 1) {
                value.scl(1 / length);
                // Лівий стік тягнеться за пальцем: розвернутися можна одразу, не вертаючись до центру
                if (follow) origin.set(x, y).mulAdd(value, -stickRadius);
            }
        }

        void release() {
            pointer = NONE;
            value.setZero();
        }
    }

    private static final class Button {
        float x, y, radius;
        boolean visible;
        Texture icon;
        int count;
        float flash;

        Button(String iconPath) {
            icon = iconPath == null ? null : Assets.texture(iconPath);
        }

        void set(float x, float y, float radius) {
            this.x = x;
            this.y = y;
            this.radius = radius;
        }
    }
}
