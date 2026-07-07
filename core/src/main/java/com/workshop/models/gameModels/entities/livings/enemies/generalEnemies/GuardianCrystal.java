package com.workshop.models.gameModels.entities.livings.enemies.generalEnemies;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.enums.EventType;
import com.workshop.models.gameModels.entities.livings.enemies.GroundEnemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.services.PhysicState;
import com.workshop.services.eventManagers.EventManager;

public class GuardianCrystal extends GroundEnemy {

    private Vector2 knightPosition;

    private final float VISION_RANGE = 450f;

    private final Rectangle laserHitBox = new Rectangle();
    private float currentLaserLength = 0f;
    private boolean isAiming = false;
    private boolean isFiring = false;

    private float shootTimer = 0f;
    private float enrageTimer = 0f;
    private final float ENRAGE_DURATION = 4.0f;

    public GuardianCrystal(Vector2 position, Direction startDirection) {
        super(5, position);
        this.currentDirection = startDirection;
        this.state = EnemyState.NORMAL_MOVING;
        this.enemyHitBox = new Rectangle(position.x, position.y, 60, 90);
    }

    public void updateKnightPosition(Vector2 knightPosition) {
        this.knightPosition = knightPosition;
    }

    @Override
    protected void enemyAI(float delta) {
        if (state == EnemyState.DEAD || state == EnemyState.HIT) {
            return;
        }

        if (state == EnemyState.NORMAL_MOVING) {
            normalMoving();

            if (isKnightInVision()) {
                beforeAttacking();
            }
        }
        else if (state == EnemyState.ATTACKING) {
            attacking(delta);
        }
        else if (state == EnemyState.MOVING_TOWARD_KNIGHT) {

            // ۱. آپدیت تایمرِ هجوم
            enrageTimer -= delta;

            // ۲. چک کردن شرایط پایان هجوم (برخورد به دیوار یا اتمام زمان)
            boolean hitWall = activePhysicStates.contains(PhysicState.WALL_LEFT) ||
                activePhysicStates.contains(PhysicState.WALL_RIGHT);

            if (hitWall || enrageTimer <= 0f) {

                if (hitWall) {
                    reverseDirection(); // اگر به خاطر دیوار بود، برگرد
                }

                state = EnemyState.NORMAL_MOVING;
                enrageTimer = 0f;
                velocity.x = 0;

            } else {
                // ۳. اگر هیچ مانعی نبود و زمان داشت، حرکت رو اجرا کن
                movingTowardKnight();
            }
        }
    }

    @Override
    protected void normalMoving() {
        velocity.x = 0;
    }

    @Override
    protected void beforeAttacking() {
        state = EnemyState.ATTACKING;
        shootTimer = 0.4f;
    }

    private void attacking(float delta) {
        velocity.x = 0;
        shootTimer -= delta;
        currentLaserLength = calculateLaserLengthToWall();

        if (shootTimer > 0.1f) {
            handleAimingPhase();
        }
        else if (shootTimer > 0f) {
            handleFiringPhase();
        }
        else {
            finishAttackingAndEnrage();
        }
    }

    private void movingTowardKnight() {
        // فقط تعیین جهت نسبت به شوالیه و اعمال سرعت
        if (knightPosition != null) {
            currentDirection = (knightPosition.x > position.x) ? Direction.RIGHT : Direction.LEFT;
        }

        applyHorizontalMovement(currentDirection, velocity, 280f);
    }

    private void handleAimingPhase() {
        isAiming = true;
        isFiring = false;
        laserHitBox.set(0, 0, 0, 0);
    }

    private void handleFiringPhase() {
        isAiming = false;
        isFiring = true;

        float laserHeight = 30f;
        float laserY = position.y + 40;

        if (currentDirection == Direction.RIGHT) {
            laserHitBox.set(position.x + 60, laserY, currentLaserLength, laserHeight);
        } else {
            laserHitBox.set(position.x - currentLaserLength, laserY, currentLaserLength, laserHeight);
        }
    }

    private void finishAttackingAndEnrage() {
        isAiming = false;
        isFiring = false;
        laserHitBox.set(0, 0, 0, 0);

        state = EnemyState.MOVING_TOWARD_KNIGHT;
        enrageTimer = ENRAGE_DURATION;
    }

    private boolean isKnightInVision() {
        if (knightPosition == null) return false;

        float distanceX = Math.abs(knightPosition.x - position.x);
        float distanceY = Math.abs(knightPosition.y - position.y);

        if (distanceX <= VISION_RANGE && distanceY <= 80f) {
            if (currentDirection == Direction.RIGHT && knightPosition.x > position.x) {
                return true;
            }
            if (currentDirection == Direction.LEFT && knightPosition.x < position.x) {
                return true;
            }
        }
        return false;
    }

    private float calculateLaserLengthToWall() {
        float maxLength = 800f;
        return maxLength;
    }

    @Override
    public void takeDamage(int damage) {
        if (state == EnemyState.DEAD || state == EnemyState.DYING) return;

        decreaseHp(damage);
        EventManager.getInstance().notify(EventType.TAKE_DAMAGE, null);

        if (getHp() <= 0) {
            startDying();
            isAiming = false;
            isFiring = false;
            laserHitBox.set(0, 0, 0, 0);
            return;
        }

        state = EnemyState.HIT;
        hitTimer = 0.15f;
    }

    @Override
    protected void updateHit(float delta) {
        if (state == EnemyState.HIT) {
            hitTimer -= delta;
            if (hitTimer <= 0f) {
                state = (enrageTimer > 0) ? EnemyState.MOVING_TOWARD_KNIGHT : EnemyState.NORMAL_MOVING;
            }
        }
    }

    public Rectangle getLaserHitBox() { return laserHitBox; }
    public float getCurrentLaserLength() { return currentLaserLength; }
    public boolean isAiming() { return isAiming; }
    public boolean isFiring() { return isFiring; }
}
