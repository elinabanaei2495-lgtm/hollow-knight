package com.workshop.models.gameModels.entities.livings.enemies;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.services.PhysicState;

public abstract class FlyingEnemy extends Enemy {

    protected float visionRange;
    protected float loseSightRange;
    protected float flySpeed;
    protected Vector2 knightPosition;

    // اضافه شدن تایمر برای مدت زمان دور شدن از مانع
    protected float bounceTimer = 0f;

    public FlyingEnemy(int firstHp, Vector2 position, float visionRange) {
        super(firstHp, position);
        this.visionRange = visionRange;
        this.loseSightRange = visionRange * 1.5f;
    }

    public void updateKnightPosition(Vector2 knightPosition) {
        this.knightPosition = knightPosition;
    }

    @Override
    protected void beforeAttacking() {
        state = EnemyState.MOVING_TOWARD_KNIGHT;
    }

    /**
     * متد جدید برای هندل کردن برخورد با محیط اطراف (سقف، کف، دیوارها)
     * خروجی true به این معنی است که در حال دور شدن از دیوار است و نباید به سمت شوالیه برود.
     */
    protected boolean handleEnvironmentBounce(float delta) {
        if (bounceTimer > 0) {
            bounceTimer -= delta;
            return true; // تا زمانی که تایمر صفر نشده، فقط از مانع دور شو
        }

        boolean bounced = false;
        float bounceSpeed = flySpeed * 0.7f; // سرعت برگشت از دیوار کمی کمتر از سرعت پرواز است

        // برخورد به دیوارهای افقی
        if (activePhysicStates.contains(PhysicState.WALL_RIGHT)) {
            velocity.x = -bounceSpeed;
            bounced = true;
        } else if (activePhysicStates.contains(PhysicState.WALL_LEFT)) {
            velocity.x = bounceSpeed;
            bounced = true;
        }

        // برخورد به سقف یا کف زمین
        if (activePhysicStates.contains(PhysicState.CEILING)) {
            velocity.y = -bounceSpeed;
            bounced = true;
        } else if (activePhysicStates.contains(PhysicState.GROUND)) {
            velocity.y = bounceSpeed;
            bounced = true;
        }

        // اگر برخوردی ثبت شد، تایمر را تنظیم کن
        if (bounced) {
            bounceTimer = 0.3f; // برای 0.3 ثانیه از دیوار دور بماند
            return true;
        }

        return false;
    }

    @Override
    protected void enemyAI(float delta) {
        if (state == EnemyState.DEAD || state == EnemyState.HIT) {
            return;
        }

        // ۱. ابتدا فیزیک محیط را چک می‌کنیم
        if (handleEnvironmentBounce(delta)) {
            return; // اگر در حال برخورد و برگشت از مانع است، تعقیب شوالیه متوقف شود
        }

        // ۲. هوش مصنوعی عادی (تعقیب شوالیه)
        if (state == EnemyState.NORMAL_MOVING && canSeeKnight()) {
            beforeAttacking();
        }

        if (state == EnemyState.MOVING_TOWARD_KNIGHT && knightPosition != null) {
            if (hasLostKnight()) {
                state = EnemyState.NORMAL_MOVING;
            } else {
                chaseKnight();
            }
        } else if (state == EnemyState.NORMAL_MOVING) {
            normalMoving();
        }
    }

    public boolean canSeeKnight() {
        if (knightPosition == null) return false;
        return this.position.dst(knightPosition) <= visionRange;
    }

    public boolean hasLostKnight() {
        if (knightPosition == null) return true;
        return this.position.dst(knightPosition) > loseSightRange;
    }

    protected void chaseKnight() {
        Vector2 targetPosition = new Vector2(knightPosition.x, knightPosition.y + 20f);
        float distance = this.position.dst(targetPosition);

        if (distance > 10f) {
            Vector2 direction = targetPosition.sub(this.position).nor();
            this.velocity.set(direction.scl(flySpeed));
        } else {
            this.velocity.set(0, 0);
        }
    }

    @Override
    public void collideWithKnight(Vector2 knightPosition) {
        super.collideWithKnight(knightPosition);

        if (state != EnemyState.ATTACKING) return;

        float horizontalForce = 120f;
        float verticalForce = 50f;

        if (this.position.x > knightPosition.x) {
            this.velocity.set(horizontalForce, verticalForce);
        } else {
            this.velocity.set(-horizontalForce, verticalForce);
        }
    }

    @Override
    public void hasHitted() {
        if (knightPosition != null) {
            Vector2 knockbackDir = new Vector2(this.position).sub(knightPosition).nor();
            this.velocity.set(knockbackDir.scl(200f));
        }
        state = EnemyState.HIT;
    }
}
