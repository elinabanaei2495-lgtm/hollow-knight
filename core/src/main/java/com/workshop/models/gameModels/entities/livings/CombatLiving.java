package com.workshop.models.gameModels.entities.livings;

import com.badlogic.gdx.math.Vector2;
import com.workshop.services.PhysicState;

import java.util.EnumSet;

public abstract class CombatLiving extends Living{
    // تنظیمات چشمک زدن اسپرایت بعد از ضربه خوردن
    private static final float HIT_FLASH_DURATION = 0.3f;
    private static final float HIT_FLASH_BLINK_INTERVAL = 0.06f;

    protected float hitTimer=0f;
    protected float attackTimer;
    private float hitFlashTimer = 0f;
    private final int amountOfDamage;
    public final EnumSet<PhysicState> activePhysicStates = EnumSet.noneOf(PhysicState.class);


    public CombatLiving(int firstHp, Vector2 position) {
        super(firstHp, position);
        amountOfDamage=1;
    }


    public final void updateCombat(float delta) {
        updateHit(delta);
        updateAttack(delta);
        updateHitFlash(delta);
    }

    // ==========================================
    // چشمک زدن اسپرایت بعد از ضربه خوردن
    // ==========================================

    /** کلاس‌های فرزند باید این متد را داخل takeDamage صدا بزنند */
    protected void startHitFlash() {
        hitFlashTimer = HIT_FLASH_DURATION;
    }

    protected void updateHitFlash(float delta) {
        if (hitFlashTimer > 0f) {
            hitFlashTimer -= delta;
        }
    }

    public boolean isHitFlashVisible() {
        if (hitFlashTimer <= 0f) return true;
        return ((int) (hitFlashTimer / HIT_FLASH_BLINK_INTERVAL)) % 2 == 0;
    }

    public int getAmountOfDamage() {
        return amountOfDamage;
    }
    
    public boolean isOnGround() {
        return activePhysicStates.contains(PhysicState.GROUND);
    }

    public abstract void takeDamage(int damage);

    protected abstract void updateAttack(float delta);

    public abstract void attack();

    protected abstract void updateHit(float delta);

    protected abstract void hasHitted();
}
