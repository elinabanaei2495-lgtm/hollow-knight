package com.workshop.models.gameModels.entities.livings.enemies;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.services.PhysicState;

public abstract class GroundEnemy extends Enemy {

    protected float speed = 200f;
    protected Direction currentDirection = Direction.RIGHT;

    // ۱. متغیرهای جدید برای تنظیم پرتاب به عقب (مقادیر پیش‌فرض برای دشمنان عادی مثل Crawlid)
    protected float collisionKnockback = 100f;
    protected float damageKnockback = 150f;

    public GroundEnemy(int firstHp, Vector2 position) {
        super(firstHp, position);
    }

    @Override
    protected void beforeAttacking() {}

    @Override
    public void collideWithKnight(Vector2 knightPosition) {
        super.collideWithKnight(knightPosition);

        if (state != EnemyState.ATTACKING) return;

        // ۲. استفاده از متغیر به جای عدد ثابت
        if (this.position.x > knightPosition.x) {
            velocity.x = collisionKnockback;
        } else {
            velocity.x = -collisionKnockback;
        }
    }

    @Override
    protected void normalMoving() {
        applyHorizontalMovement(currentDirection, velocity, speed);
    }

    @Override
    protected void enemyAI(float delta) {
        if (state == EnemyState.DEAD || state == EnemyState.HIT) return;

        if (currentDirection == Direction.RIGHT && activePhysicStates.contains(PhysicState.WALL_RIGHT)) {
            reverseDirection();
        } else if (currentDirection == Direction.LEFT && activePhysicStates.contains(PhysicState.WALL_LEFT)) {
            reverseDirection();
        }

        if (state == EnemyState.NORMAL_MOVING) {
            normalMoving();
        }
    }

    public void reverseDirection() {
        if (currentDirection == Direction.RIGHT) {
            currentDirection = Direction.LEFT;
        } else {
            currentDirection = Direction.RIGHT;
        }
    }

    @Override
    public void hasHitted() {
        // ۳. استفاده از متغیر به جای عدد ثابت
        if (currentDirection == Direction.RIGHT) {
            velocity.x = -damageKnockback;
        } else {
            velocity.x = damageKnockback;
        }
        state = EnemyState.HIT;
    }

    @Override
    public boolean isFacingRight() {
        // جهت نمایش از جهت منطقی دشمن می‌آید نه از سرعت لحظه‌ای
        // (سرعت هنگام ایستادن صفر و هنگام ناک‌بک برعکس می‌شود و اسپرایت را می‌لرزاند)
        return currentDirection == Direction.RIGHT;
    }
}
