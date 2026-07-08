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

    private final float VISION_RANGE = 1000f;

    private final Rectangle laserHitBox = new Rectangle();
    private float currentLaserLength = 0f;
    private boolean isAiming = false;
    private boolean isFiring = false;

    private float shootTimer = 0f;
    private float enrageTimer = 0f;
    private final float ENRAGE_DURATION = 4.0f;

    public GuardianCrystal(Vector2 position) {
        super(5, position);
        this.currentDirection = Direction.RIGHT;
        this.state = EnemyState.NORMAL_MOVING;
        this.enemyHitBox = new Rectangle(position.x, position.y, 100, 140);
    }

    public void updateKnightPosition(Vector2 knightPosition) {
        this.knightPosition = knightPosition;
    }

    // ناحیه مرده برای جلوگیری از چپ/راست شدن پیاپی جهت وقتی شوالیه دقیقا بالای دشمن است
    private static final float DIRECTION_DEADZONE = 30f;

    private float getCenterX() {
        return position.x + enemyHitBox.width / 2f;
    }

    private void faceKnight() {
        if (knightPosition == null) return;
        float dx = knightPosition.x - getCenterX();
        if (Math.abs(dx) > DIRECTION_DEADZONE) {
            currentDirection = (dx > 0) ? Direction.RIGHT : Direction.LEFT;
        }
    }

    private void cancelLaser() {
        isAiming = false;
        isFiring = false;
        laserHitBox.set(0, 0, 0, 0);
    }

    @Override
    public void collideWithKnight(Vector2 knightPosition) {
        // برخورد بدنی نباید گاردین را وارد ATTACKING (لیزر) کند یا به آن ناک‌بک بدهد؛
        // دمیج تماس به شوالیه در CollisionService جداگانه اعمال می‌شود.
        // (قبلا متد ارثی باعث می‌شد هر فریم بین Shoot/Run سوییچ کند => لرزش شدید انیمیشن)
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
        faceKnight();
        state = EnemyState.ATTACKING;
        shootTimer = 1.0f; // 🌟 افزایش زمان به 0.8 ثانیه تا ۷ فریمِ کامل فرصت پخش داشته باشند
    }

    private void attacking(float delta) {
        velocity.x = 0;
        shootTimer -= delta;
        currentLaserLength = calculateLaserLengthToWall();

        if (shootTimer > 0.4f) {
            // 🌟 ۰.۶ ثانیه اول (فریم ۱ تا ۶) فقط هدف‌گیری می‌کند و دمیج نمی‌زند
            handleAimingPhase();
        }
        else if (shootTimer > 0f) {
            // 🌟 ۰.۲ ثانیه آخر (فریم آخر انیمیشن)، لیزر فعال می‌شود
            handleFiringPhase();
        }
        else {
            finishAttackingAndEnrage();
        }
    }

    private void movingTowardKnight() {
        // فقط تعیین جهت نسبت به شوالیه و اعمال سرعت
        faceKnight();

        applyHorizontalMovement(currentDirection, velocity, 280f);
    }

    private void handleAimingPhase() {
        isAiming = true;
        isFiring = false;

        // خط باریک نشانه‌گیری (فقط برای رندر؛ دمیج فقط در isFiring اعمال می‌شود)
        float aimY = position.y + 53;
        if (currentDirection == Direction.RIGHT) {
            laserHitBox.set(position.x + 60, aimY, currentLaserLength, 4f);
        } else {
            laserHitBox.set(position.x + 40 - currentLaserLength, aimY, currentLaserLength, 4f);
        }
    }

    private void handleFiringPhase() {
        isAiming = false;
        isFiring = true;

        float laserHeight = 30f;
        float laserY = position.y + 40;

        if (currentDirection == Direction.RIGHT) {
            laserHitBox.set(position.x + 60, laserY, currentLaserLength, laserHeight);
        } else {
            laserHitBox.set(position.x + 40 - currentLaserLength, laserY, currentLaserLength, laserHeight);
        }
    }

    private void finishAttackingAndEnrage() {
        cancelLaser();

        state = EnemyState.MOVING_TOWARD_KNIGHT;
        enrageTimer = ENRAGE_DURATION;
    }

    private boolean isKnightInVision() {
        if (knightPosition == null) return false;

        float distanceX = Math.abs(knightPosition.x - getCenterX());
        float distanceY = Math.abs(knightPosition.y - position.y);

        // --- برای دیباگ: اگر خواستی این دو خط رو از کامنت دربیار تا دقیق ببینی فاصله‌ها چنده ---
        // System.out.println("Knight X: " + knightPosition.x + " | Enemy X: " + position.x + " | Dir: " + currentDirection);
        // System.out.println("Dist X: " + distanceX + " | Dist Y: " + distanceY);

        if (distanceX <= VISION_RANGE && distanceY <= 150f) {

            // شوالیه سمت راستشه و دشمن هم داره راست رو نگاه می‌کنه
            if (currentDirection == Direction.RIGHT && knightPosition.x > getCenterX()) {
                return true;
            }

            // شوالیه سمت چپشه و دشمن هم داره چپ رو نگاه می‌کنه
            if (currentDirection == Direction.LEFT && knightPosition.x < getCenterX()) {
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

        faceKnight();

        if (getHp() <= 0) {
            startDying();
            cancelLaser();
            return;
        }

        // اگر وسط نشانه‌گیری/شلیک ضربه خورد، لیزر باید کامل قطع شود (قبلا فلگ‌ها فعال می‌ماندند)
        cancelLaser();

        state = EnemyState.HIT;
        hitTimer = 0.20f;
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

    public final void update(float delta) {
        if (state == EnemyState.DEAD) return;

        // اگر در حال مرگ است، فقط تایمرِ مرگ را آپدیت کن و از متد خارج شو
        if (state == EnemyState.DYING) {
            updateDying(delta);
            return;
        }

        // این دو خط فقط زمانی اجرا میشن که دشمن زنده باشه و در حال مرگ نباشه
        enemyAI(delta);
        updateHit(delta);

        // 🌟 اصلاح بسیار مهم:
        // فقط مختصات آپدیت می‌شود تا عرض و ارتفاعی که در فرزندان تنظیم کردیم دست‌نخورده بماند
        enemyHitBox.setPosition(position.x, position.y);
    }


    public Rectangle getLaserHitBox() { return laserHitBox; }
    public float getCurrentLaserLength() { return currentLaserLength; }
    public boolean isAiming() { return isAiming; }
    public boolean isFiring() { return isFiring; }
}
