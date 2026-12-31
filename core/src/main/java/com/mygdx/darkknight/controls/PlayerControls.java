package com.mygdx.darkknight.controls;

import com.badlogic.gdx.math.Vector2;

/**
 * Чого хоче гравець: куди йти, куди цілитися, чи бити. TbGame питає про це однаково,
 * а відповідають або клавіатура з мишею, або сенсорний екран.
 */
public interface PlayerControls {
    /** Зчитує ввід поточного кадру, поки гра йде. */
    void update(float delta, AimAssist aimAssist);

    /** Напрям руху, довжина від 0 до 1. */
    Vector2 getMove();

    /** Точка у світі, в яку дивиться герой. */
    Vector2 getAimPoint();

    boolean isAttackRequested();

    /** Удар відбувся, запит виконано. */
    void attackDone();

    /** Номер щойно вибраної зброї або -1. */
    int getWeaponSlot();

    /** Щойно вибране зілля (F, G, H) або 0. */
    char getSpell();

    boolean isInteractPressed();

    /** Пауза працює і на самій паузі, тож перевіряється окремо від update(). */
    boolean isPausePressed();

    /** Забути все натиснуте: відкрилося меню чи діалог. */
    void reset();

    /** Те, що про прицілювання знає лише світ гри. */
    interface AimAssist {
        /** Центр героя на підлозі світу. */
        Vector2 getHeroCenter();

        /** Екранні координати (y згори) у світові. */
        Vector2 toWorld(float screenX, float screenY);

        /** Найближчий видимий ворог або null, якщо цілитися нема в кого. */
        Vector2 findTarget();
    }
}
