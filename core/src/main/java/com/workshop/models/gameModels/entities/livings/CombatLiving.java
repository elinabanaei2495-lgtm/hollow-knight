package com.workshop.models.gameModels.entities.livings;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.enums.EventType;
import com.workshop.services.PhysicState;
import com.workshop.services.eventManagers.EventManager;

import java.util.EnumSet;

public abstract class CombatLiving extends Living{
    protected float hitTimer=0f;
    protected float attackTimer;
    private final int amountOfDamage;
    public final EnumSet<PhysicState> activePhysicStates = EnumSet.noneOf(PhysicState.class);


    public CombatLiving(int firstHp, Vector2 position) {
        super(firstHp, position);
        amountOfDamage=1;
    }


    public final void updateCombat(float delta) {
        updateHit(delta);
        updateAttack(delta);
    }

    public int getAmountOfDamage() {
        return amountOfDamage;
    }

    // متد کمکی برای خوانایی بهتر در کلاس‌های فرزند
    public boolean isOnGround() {
        return activePhysicStates.contains(PhysicState.GROUND);
    }

    public abstract void takeDamage(int damage);

    protected abstract void updateAttack(float delta);

    public abstract void attack();

    protected abstract void updateHit(float delta);

    protected abstract void hasHitted();
}
