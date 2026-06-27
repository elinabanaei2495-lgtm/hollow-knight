package com.workshop.models.gameModels.entities.livings.enemies.generalEnemies;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.enemies.GroundEnemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.services.PhysicState;

public class HuskHornhead extends GroundEnemy {

    private final float walkDuration = 3.0f;
    private final float restDuration = 1.5f;
    private float movementTimer = walkDuration;
    private boolean isResting = false;

    private final float chargeSpeed = 350f;

    private final float visionWidth = 350f;
    private final float loseSightWidth = 550f;
    private final float visionHeight = 80f;

    private Vector2 knightPosition;

    public HuskHornhead(Vector2 position) {
        super(3, position);
        this.speed = 120f;
        this.enemyHitBox = new Rectangle(position.x, position.y, 75, 150);
        this.collisionKnockback = 250f; // پرتابِ بیشتر وقتی با شوالیه شاخ به شاخ میشه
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

    @Override
    protected void beforeAttacking() {
        state = EnemyState.MOVING_TOWARD_KNIGHT;
        if (knightPosition != null) {
            currentDirection = (knightPosition.x > this.position.x) ? Direction.RIGHT : Direction.LEFT;
        }
    }

    @Override
    protected void enemyAI(float delta) {
        if (state == EnemyState.DEAD || state == EnemyState.HIT) {
            return;
        }

        // ۱. چک کردن برخورد با دیوار در هر وضعیتی که هست
        boolean hitWall = (currentDirection == Direction.RIGHT && activePhysicStates.contains(PhysicState.WALL_RIGHT)) ||
            (currentDirection == Direction.LEFT && activePhysicStates.contains(PhysicState.WALL_LEFT));

        if (hitWall) {
            // اگر در حال هجوم بود، حرکتش رو نرمال کن و بگو راه بره
            if (state == EnemyState.MOVING_TOWARD_KNIGHT) {
                state = EnemyState.NORMAL_MOVING;
                isResting = false;
                movementTimer = walkDuration;
            }
            reverseDirection(); // در هر صورت جهتش رو عوض کن
        }

        // ۲. منطق حالت عادی
        if (state == EnemyState.NORMAL_MOVING) {
            movementTimer -= delta;

            if (movementTimer <= 0) {
                isResting = !isResting;
                movementTimer = isResting ? restDuration : walkDuration;
                if (!isResting) reverseDirection();
            }

            normalMoving();

            if (isKnightInVision(visionWidth)) {
                beforeAttacking();
            }
        }
        // ۳. منطق حالت هجوم
        else if (state == EnemyState.MOVING_TOWARD_KNIGHT) {
            if (!isKnightInVision(loseSightWidth)) {
                state = EnemyState.NORMAL_MOVING;
                isResting = true;
                movementTimer = restDuration;
                velocity.x = 0;
            } else {
                applyHorizontalMovement(currentDirection, velocity, chargeSpeed);
            }
        }
    }

    private boolean isKnightInVision(float currentVisionWidth) {
        if (knightPosition == null) return false;

        float deltaX = knightPosition.x - this.position.x;
        float deltaY = Math.abs(knightPosition.y - this.position.y);

        if (deltaY > visionHeight / 2) {
            return false;
        }

        if (currentDirection == Direction.RIGHT && deltaX > 0 && deltaX <= currentVisionWidth) {
            return true;
        }
        return currentDirection == Direction.LEFT && deltaX < 0 && Math.abs(deltaX) <= currentVisionWidth;
    }
}
