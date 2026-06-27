package com.workshop.models.gameModels.entities.livings.mainKnight;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.charms.Charm;
import com.workshop.models.gameModels.entities.Moveable;
import com.workshop.models.gameModels.entities.livings.CombatLiving;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.Ability;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.MovementState;

import java.util.ArrayList;

public class HollowKnight extends CombatLiving implements Moveable {

    private static final float WALK_SPEED = 250f;
    private static final float RUN_SPEED = 500f;
    private static final float JUMP_VELOCITY = 1000f;
    private static final float DOUBLE_JUMP_VELOCITY = 800f; // سرعت پرش دوم (کمی کمتر از پرش اول)
    private static final float DASH_SPEED = 1200f; // سرعت دش بالا در نظر گرفته شده

    private ArrayList<Charm> charms;
    private ArrayList<Ability> abilities;

    private static HollowKnight instance = new HollowKnight(new Vector2(0.0f, 50.0f));

    private final Vector2 velocity = new Vector2();

    private MovementState movementState = MovementState.IDLE;
    private ActionState actionState = ActionState.NONE;
    private Direction direction = Direction.RIGHT;

    private boolean canDoubleJump = false;
    private boolean canDash = false;
    private boolean isMovingHorizontally = false;

    private float dashTimer = 0f;
    private float dashCooldownTimer = 0f; // اضافه شدن Cooldown برای دش
    private float attackCooldownTimer = 0f; // اضافه شدن Cooldown برای حمله
    private float knockbackTimer = 0f;
    private float deathTimer = 0f;

    private Rectangle knightHitBox = new Rectangle(position.x, position.y, 125, 160);

    private HollowKnight(Vector2 position) {
        super(5, position);
    }

    private float getAppropriateSpeed() {
        return RUN_SPEED;
    }
    public void moveInDirection(Direction dir) {
        this.direction = dir;
        this.isMovingHorizontally = true;

        // اصلاح مهم: فقط در صورتی استیت را عوض کن که واقعاً روی زمین باشیم
        // و سرعت رو به بالا (پرش) نداشته باشیم
        if (isOnGround() && velocity.y <= 0) {
            movementState = getAppropriateSpeed() == RUN_SPEED ? MovementState.RUN : MovementState.WALK;
        }
    }

    public void stopHorizontalMovement() {
        this.isMovingHorizontally = false;

        // اصلاح مهم: محافظت از استیت پرش
        if (isOnGround() && velocity.y <= 0 && actionState != ActionState.DASH) {
            movementState = MovementState.IDLE;
            velocity.x = 0;
        }
    }

    private void updateAirTransitions() {
        if (isOnGround()) {
            if (velocity.y <= 0) {
                if (movementState == MovementState.FALL ||
                    movementState == MovementState.JUMP ||
                    movementState == MovementState.DOUBLE_JUMP) {
                    land();
                }
            }
        } else {
            // منطق طلاییِ انیمیشن مبتنی بر فیزیک:
            // استیتِ روی هوا، فقط و فقط توسط جاذبه و سرعت تعیین می‌شود!
            if (actionState != ActionState.DASH) {

                if (velocity.y > 0) {
                    // در حال بالا رفتن هستیم!
                    // اگر دابل جامپ نیستیم، حتماً باید استیت پرش ثابت بماند
                    if (movementState != MovementState.DOUBLE_JUMP) {
                        movementState = MovementState.JUMP;
                    }
                }
                else if (velocity.y < 0) {
                    // جاذبه بر پرش غلبه کرد و در حال سقوط هستیم!
                    movementState = MovementState.FALL;
                }

            }
        }
    }

    public void normalMoving() {
        // اگر پرت شده بودیم یا وسط دش کردنیم، حرکت عادی نادیده گرفته میشه
        if (knockbackTimer > 0 || actionState == ActionState.DASH) return;

        if (isMovingHorizontally) {
            applyHorizontalMovement(direction, velocity, getAppropriateSpeed());
        } else {
            velocity.x = 0;
        }
    }

    public void initiateJump() {
        if (isOnGround()) {
            // پرش اول از روی زمین
            velocity.y = JUMP_VELOCITY;
            movementState = MovementState.JUMP;
            canDoubleJump = true; // فعال کردن قابلیت دابل جامپ
        }
        else if (canDoubleJump) {
            // پرش دوم (دابل جامپ) روی هوا
            velocity.y = DOUBLE_JUMP_VELOCITY;
            movementState = MovementState.DOUBLE_JUMP;
            canDoubleJump = false; // مصرف شدن دابل جامپ
        }
    }

    public void stopJump() {
        // Variable Jump Height: اگر دکمه رو زود ول کرد، سرعت بالا رفتن کم بشه
        if ((movementState == MovementState.JUMP || movementState == MovementState.DOUBLE_JUMP) && velocity.y > 0) {
            velocity.y *= 0.4f;
        }
    }

    public void jump(float delta) {
        if (knockbackTimer > 0 || actionState == ActionState.DASH) return;

        if (isMovingHorizontally) {
            applyHorizontalMovement(direction, velocity, getAppropriateSpeed());
        } else {
            velocity.x = 0;
        }
    }

    public void idle() {
        if (knockbackTimer > 0 || actionState == ActionState.DASH) return;
        velocity.x = 0.0f;
    }

    public void dash() {
        // مدل فقط قانون خودش رو چک می‌کنه: آیا قابلیت دش دارم و آیا Cooldown تموم شده؟
        if (!canDash || dashCooldownTimer > 0 || direction == null) {
            return;
        }

        canDash = false;
        actionState = ActionState.DASH;
        dashTimer = 0.25f; // مدت زمانی که دش طول میکشه
        dashCooldownTimer = 1.0f; // تا ۱ ثانیه دیگه نمیشه دش کرد

        velocity.y = 0; // در حین دش عمودی نمی‌افتد (جاذبه در Room باید خاموش شود)
        velocity.x = direction == Direction.RIGHT ? DASH_SPEED : -DASH_SPEED;
    }

    @Override
    public void attack() {
        // مدل چک میکنه که آیا Cooldown شمشیر تموم شده؟
        if (direction == null || attackCooldownTimer > 0) {
            return;
        }

        actionState = ActionState.ATTACK;
        attackTimer =0.5f; // مدت زمان انیمیشن حمله
        attackCooldownTimer = 0.4f; // وقفه تا حمله بعدی
    }

    public void applyAttackRecoil() {
        knockbackTimer = 0.1f;
        float recoilForce = 250f;

        if (direction == Direction.RIGHT) {
            velocity.x = -recoilForce;
        } else if (direction == Direction.LEFT) {
            velocity.x = recoilForce;
        }
    }

    @Override
    public void takeDamage(int damage) {
        if (actionState == ActionState.HIT || actionState == ActionState.DEAD) return;

        System.out.println(hp);
        decreaseHp(damage);
        if (getHp() <= 0) {
            die();
            return;
        }
        hasHitted();
    }

    public void hasHitted() {
        actionState = ActionState.HIT;
        hitTimer = 0.2f; // گیج بودن
        knockbackTimer = 0.25f; // زمان پرت شدن روی هوا

        float knockbackForce = 450f;
        if (direction == Direction.RIGHT) {
            velocity.x = -knockbackForce;
        } else {
            velocity.x = knockbackForce;
        }
        velocity.y = 400f; // پرت شدن رو به بالا

        movementState = MovementState.JUMP;
    }

    public void fall(float delta) {
        if (isOnGround() || knockbackTimer > 0 || actionState == ActionState.DASH) return;

        if (isMovingHorizontally) {
            applyHorizontalMovement(direction, velocity, getAppropriateSpeed());
        } else {
            velocity.x = 0;
        }
    }

    public void land() {
        canDoubleJump = true;
        canDash = true;

        if (isMovingHorizontally) {
            movementState = getAppropriateSpeed() == RUN_SPEED ? MovementState.RUN : MovementState.WALK;
        } else {
            movementState = MovementState.IDLE;
            velocity.x = 0;
        }
    }

    private void die() {
        actionState = ActionState.DEAD;
        movementState = MovementState.IDLE;
        velocity.set(0, 0);
        deathTimer = 2.0f;
    }

    private void handleDeathAnimation(float delta) {
        if (deathTimer > 0) deathTimer -= delta;
    }

    public boolean isReadyToEndGame() {
        return actionState == ActionState.DEAD && deathTimer <= 0f;
    }

    public void update(float delta) {
        if (actionState == ActionState.DEAD) {
            handleDeathAnimation(delta);
            return;
        }

        updateTimers(delta); // متد جدید برای آپدیت تایمرهای Cooldown
        updateAction(delta);
        updateCombat(delta);
        updateMovement(delta);

        knightHitBox.set(position.x, position.y, 125,160 );
    }

    private void updateTimers(float delta) {
        if (dashCooldownTimer > 0) dashCooldownTimer -= delta;
        if (attackCooldownTimer > 0) attackCooldownTimer -= delta;
    }

    public void updateMovement(float delta) {
        updateAirTransitions();

        switch (movementState) {
            case FALL -> fall(delta);
            case JUMP, DOUBLE_JUMP -> jump(delta);
            case WALK, RUN -> normalMoving();
            case IDLE -> idle();
        }
    }

    public void updateAction(float delta) {
        if (knockbackTimer > 0) {
            knockbackTimer -= delta;
        }
        updateDash(delta);
    }

    private void updateDash(float delta) {
        if (actionState != ActionState.DASH) return;

        dashTimer -= delta;

        // وقتی زمان دش تمام شد
        if (dashTimer <= 0f) {
            actionState = ActionState.NONE;
            if (!isMovingHorizontally) {
                velocity.x = 0;
            } else {
                velocity.x = (direction == Direction.RIGHT) ? getAppropriateSpeed() : -getAppropriateSpeed();
            }
        }
    }

    @Override
    protected void updateHit(float delta) {
        if (actionState != ActionState.HIT) return;

        hitTimer -= delta;
        if (hitTimer <= 0f) {
            actionState = ActionState.NONE;
        }
    }

    @Override
    public void updateAttack(float delta) {
        if (actionState != ActionState.ATTACK) return;

        attackTimer -= delta;
        if (attackTimer <= 0f) {
            actionState = ActionState.NONE;
        }
    }


    // --- Getters & Setters ---

    public Vector2 getVelocity() { return velocity; }
    public MovementState getMovementState() { return movementState; }
    public ActionState getActionState() { return actionState; }
    public Direction getDirection() { return direction; }
    public boolean canDash() { return canDash; }
    public boolean canDoubleJump() { return canDoubleJump; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public Rectangle getKnightHitBox() { return knightHitBox; }
    public static HollowKnight getInstance() { return instance; }
}
