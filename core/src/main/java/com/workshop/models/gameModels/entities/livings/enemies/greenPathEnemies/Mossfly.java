package com.workshop.models.gameModels.entities.livings.enemies.greenPathEnemies;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.enemies.FlyingEnemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;

public class Mossfly extends FlyingEnemy {

    private float takeOffTimer = 0f;

    public Mossfly(Vector2 position) {
        super(2, position, 330.0f);
        this.flySpeed = 250f;
    }

    @Override
    public void normalMoving() {
        if (state == EnemyState.NORMAL_MOVING) {
            velocity.set(0, 0);
        }
    }

    @Override
    protected void beforeAttacking() {
        state = EnemyState.MOVING_TOWARD_KNIGHT;
        takeOffTimer = 0.5f;
        velocity.set(40.0f, 260f);
    }

    @Override
    protected void enemyAI(float delta) {
        if (state == EnemyState.DEAD || state == EnemyState.HIT) {
            return;
        }

        // ۱. همیشه تایمرِ پرشِ اولیه را کم می‌کنیم
        if (takeOffTimer > 0) {
            takeOffTimer -= delta;
        }

        // ۲. واکنش به دیوار و سقف (فراخوانی متد جدید کلاس پدر)
        if (handleEnvironmentBounce(delta)) {
            return;
        }

        // ۳. منطق عادی ماس‌فلای
        if (state == EnemyState.NORMAL_MOVING) {
            normalMoving();
            if (canSeeKnight()) {
                beforeAttacking();
            }
        }
        else if (state == EnemyState.MOVING_TOWARD_KNIGHT) {

            // 🌟 راه حل: چک کردن اینکه آیا شوالیه فرار کرده و دور شده است؟
            if (hasLostKnight()) {
                state = EnemyState.NORMAL_MOVING; // بی‌خیال شو و برگرد به حالت عادی
            }
            // اگر هنوز شوالیه در محدوده است، تعقیب را ادامه بده
            else if (takeOffTimer <= 0 && knightPosition != null) {
                chaseKnight();
            }

        }
    }

    @Override
    public void updateAttack(float delta) {
        if (state != EnemyState.ATTACKING) {
            return;
        }

        attackTimer -= delta;

        if (attackTimer <= 0f) {
            if (knightPosition != null && !hasLostKnight()) {
                state = EnemyState.MOVING_TOWARD_KNIGHT;
            } else {
                state = EnemyState.NORMAL_MOVING;
            }
        }
    }

    @Override
    public void hasHitted() {
        if (knightPosition != null) {
            float horizontalForce = 120f;
            float verticalForce = 50f;

            if (this.position.x > knightPosition.x) {
                this.velocity.set(horizontalForce, verticalForce);
            } else {
                this.velocity.set(-horizontalForce, verticalForce);
            }
        }
    }
}
