package com.workshop.models.gameModels.entities.livings.enemies.generalEnemies;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.enemies.GroundEnemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.services.PhysicState;

/**
 * رفتار هجوم: به محض دیدن شوالیه، جهت محل همان لحظه‌ی او را قفل می‌کند و کاملا کور به همان سمت می‌دود
 * و دیگر اهمیتی ندارد شوالیه کجا برود. هجوم فقط با یکی از این سه اتفاق تمام می‌شود:
 * 1) برخورد با خود شوالیه (collideWithKnight ارث‌رسیده از GroundEnemy)
 * 2) برخورد با مانع/دیوار
 * 3) افتادن از لبه‌ی سکو
 * هیچ محدوده‌ی گم کردن (loseSight) وجود ندارد.
 */
public class HuskHornhead extends GroundEnemy {

    private static final float WALK_DURATION = 3.0f;
    private static final float REST_DURATION = 1.5f;
    private static final float CHARGE_SPEED = 350f;
    private static final float VISION_WIDTH = 350f;
    private static final float VISION_HEIGHT = 80f;

    private float movementTimer = WALK_DURATION;
    private boolean isResting = false;

    private Vector2 knightPosition;

    public HuskHornhead(Vector2 position) {
        super(3, position);
        this.speed = 120f;
        this.enemyHitBox = new Rectangle(position.x, position.y, 75, 150);
        this.collisionKnockback = 250f;
        this.damageKnockback = 200f;
    }

    public void setKnightPosition(Vector2 knightPosition) {
        this.knightPosition = knightPosition;
    }

    @Override
    public void normalMoving() {
        if (isResting) {
            velocity.x = 0;
        } else {
            super.normalMoving();
        }
    }

    /** هدف‌گیری کور: فقط جهت محل فعلی شوالیه قفل می‌شود و دیگر به‌روز نمی‌شود */
    @Override
    protected void beforeAttacking() {
        if (knightPosition == null) {
            return;
        }
        currentDirection = (knightPosition.x > position.x) ? Direction.RIGHT : Direction.LEFT;
        state = EnemyState.MOVING_TOWARD_KNIGHT;
    }

    @Override
    protected void enemyAI(float delta) {
        if (state == EnemyState.DEAD || state == EnemyState.HIT) {
            return;
        }

        if (state == EnemyState.NORMAL_MOVING) {
            patrol(delta);
            if (isKnightInVision()) {
                beforeAttacking();
            }
        } else if (state == EnemyState.MOVING_TOWARD_KNIGHT) {
            charge();
        }
    }

    /** گشت‌زنی عادی: راه رفتن و استراحت متناوب + برگشتن از دیوار */
    private void patrol(float delta) {
        if (hasHitWallInDirection(currentDirection)) {
            reverseDirection();
        }

        movementTimer -= delta;
        if (movementTimer <= 0) {
            isResting = !isResting;
            movementTimer = isResting ? REST_DURATION : WALK_DURATION;
            if (!isResting) {
                reverseDirection();
            }
        }

        normalMoving();
    }

    /** هجوم کور در جهت قفل‌شده؛ فقط دیوار یا سقوط از لبه متوقفش می‌کند */
    private void charge() {
        boolean hitWall = hasHitWallInDirection(currentDirection);
        boolean isFallingOffLedge = !activePhysicStates.contains(PhysicState.GROUND);

        if (hitWall || isFallingOffLedge) {
            stopChargeAndRest();
            return;
        }

        applyHorizontalMovement(currentDirection, velocity, CHARGE_SPEED);
    }

    private void stopChargeAndRest() {
        state = EnemyState.NORMAL_MOVING;
        isResting = true;
        movementTimer = REST_DURATION;
        velocity.x = 0;
    }

    private boolean hasHitWallInDirection(Direction direction) {
        return (direction == Direction.RIGHT && activePhysicStates.contains(PhysicState.WALL_RIGHT))
            || (direction == Direction.LEFT && activePhysicStates.contains(PhysicState.WALL_LEFT));
    }

    /** دید فقط در جهت نگاه فعلی و در محدوده‌ی دید معمولی (بدون محدوده‌ی جدا برای گم کردن) */
    private boolean isKnightInVision() {
        if (knightPosition == null) {
            return false;
        }

        float deltaX = knightPosition.x - position.x;
        float deltaY = Math.abs(knightPosition.y - position.y);

        if (deltaY > VISION_HEIGHT / 2f) {
            return false;
        }

        if (currentDirection == Direction.RIGHT) {
            return deltaX > 0 && deltaX <= VISION_WIDTH;
        }
        return deltaX < 0 && -deltaX <= VISION_WIDTH;
    }
}
