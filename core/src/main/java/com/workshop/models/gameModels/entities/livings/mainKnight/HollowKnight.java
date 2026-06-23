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

// pogoJump and dash and doubleJump left
public class HollowKnight extends CombatLiving implements Moveable {

    private static final float WALK_SPEED = 250f;
    private static final float RUN_SPEED = 500f;
    private static final float JUMP_VELOCITY = 1000f;
    private static final float DOUBLE_JUMP_VELOCITY = 550f;
    private static final float DASH_SPEED = 700f;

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
    private float knockbackTimer = 0f;
    private float deathTimer = 0f;

    private Rectangle knightHitBox = new Rectangle(position.x, position.y, 30, 45);

    private HollowKnight(Vector2 position) {
        super(5, position);
    }

    private float getAppropriateSpeed() {
        return RUN_SPEED;
    }

    public void moveInDirection(Direction dir) {
        if (actionState == ActionState.DEAD) return;
        this.direction = dir;
        this.isMovingHorizontally = true;

        if (isOnGround()) {
            movementState = getAppropriateSpeed() == RUN_SPEED ? MovementState.RUN : MovementState.WALK;
        }
    }

    public void stopHorizontalMovement() {
        this.isMovingHorizontally = false;

        if (isOnGround()) {
            movementState = MovementState.IDLE;
            velocity.x = 0;
        }
    }

    public void normalMoving() {
        if (knockbackTimer > 0) return;

        if (isMovingHorizontally) {
            applyHorizontalMovement(direction, velocity, getAppropriateSpeed());
        } else {
            velocity.x = 0;
        }

        // دقت کن: velocity.y را صفر نمی‌کنیم تا جاذبه مختل نشود
    }

    public void initiateJump() {
        if (actionState == ActionState.DEAD) return;

        if (isOnGround()) {
            velocity.y = JUMP_VELOCITY;
            movementState = MovementState.JUMP;
        }
    }

    public void stopJump() {
        if (movementState == MovementState.JUMP && velocity.y > 0) {
            velocity.y *= 0.4f;
        }
    }

    public void jump(float delta) {
        if (knockbackTimer > 0) return;

        if (isMovingHorizontally) {
            applyHorizontalMovement(direction, velocity, getAppropriateSpeed());
        } else {
            velocity.x = 0;
        }
    }

    public void idle() {
        if (knockbackTimer > 0) return;
        velocity.x = 0.0f;
    }

    public void dash() {
        if (actionState == ActionState.DEAD) return;
        if (!canDash || direction == null) {
            return;
        }

        movementState = MovementState.IDLE;
        canDash = false;
        actionState = ActionState.DASH;
        dashTimer = 0.20f;

        velocity.y = 0; // در حین دش عمودی نمی‌افتد
        velocity.x = direction == Direction.RIGHT ? DASH_SPEED : -DASH_SPEED;
    }

    @Override
    public void attack() {
        if (actionState == ActionState.DEAD) return;
        if (actionState == ActionState.HIT || actionState == ActionState.DASH || direction == null) {
            return;
        }

        actionState = ActionState.ATTACK;
        attackTimer = 0.35f;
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
        if (actionState == ActionState.HIT || actionState == ActionState.DEAD) {
            return;
        }

        decreaseHp(damage);
        if (getHp() <= 0) {
            die();
            return;
        }
        hasHitted();
    }

    public void hasHitted() {
        actionState = ActionState.HIT;
        hitTimer = 1.0f;
        knockbackTimer = 0.25f;

        float knockbackForce = 250f;
        if (direction == Direction.RIGHT) {
            velocity.x = -knockbackForce;
        } else {
            velocity.x = knockbackForce;
        }
        velocity.y = 300f;

        movementState = MovementState.JUMP;
    }

    public void fall(float delta) {
        if (isOnGround()) return;

        if (knockbackTimer > 0) return;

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
        if (deathTimer > 0) {
            deathTimer -= delta;
        }
    }

    public boolean isReadyToEndGame() {
        return actionState == ActionState.DEAD && deathTimer <= 0f;
    }

    public void update(float delta) {
        if (actionState == ActionState.DEAD) {
            handleDeathAnimation(delta);
            return;
        }

        updateAction(delta);
        updateCombat(delta);
        updateMovement(delta);

        // آپدیت کردن جایگاه هیت‌باکس با موقعیت جدیدی که فیزیک بهمون داده
        knightHitBox.set(position.x, position.y, 30, 45);
    }

    public void updateMovement(float delta) {
        // ۱. ابتدا وضعیت کاراکتر رو بر اساس برخوردها چک می‌کنیم
        updateAirTransitions();

        // ۲. سپس منطق حرکتی رو اعمال می‌کنیم
        switch (movementState) {
            case FALL -> fall(delta);
            case JUMP -> jump(delta);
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

        dash();
        dashTimer -= delta;

        if (dashTimer <= 0f) {
            actionState = ActionState.NONE;
            if (!isMovingHorizontally) {
                velocity.x = 0;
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

    /**
     * هسته مرکزی تصمیم‌گیری شوالیه بر اساس موتور فیزیک
     */
    private void updateAirTransitions() {
        if (isOnGround()) {
            // اگر فریم قبل رو هوا بوده و الان رسید به زمین
            if (movementState == MovementState.FALL ||
                movementState == MovementState.JUMP ||
                movementState == MovementState.DOUBLE_JUMP) {
                land();
            }
        } else {
            // اگر از لبه پرتگاه افتاد یا در حال پایین آمدن است
            if (velocity.y <= 0 && actionState != ActionState.DASH) {
                movementState = MovementState.FALL;
            }
        }
    }

    public void startMovement(MovementState movementState) {
        this.movementState = movementState;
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
