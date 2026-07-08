package com.workshop.models.gameModels.entities.livings.mainKnight;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.enums.CharmType; // 🌟 ایمپورت اینام چارم‌ها
import com.workshop.models.enums.EventType;
import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.entities.Moveable;
import com.workshop.models.gameModels.entities.livings.CombatLiving;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.Ability;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.MovementState;
import com.workshop.services.eventManagers.AudioManager;
import com.workshop.services.eventManagers.EventManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class HollowKnight extends CombatLiving implements Moveable {

    private static final float WALK_SPEED = 250f;
    private static final float RUN_SPEED = 500f;
    private static final float JUMP_VELOCITY = 1000f;
    private static final float DOUBLE_JUMP_VELOCITY = 800f;
    private static final float DASH_SPEED = 1200f;
    private static final float POGO_BOUNCE_VELOCITY = 800f; // سرعت پرش پوگو بعد از ضربه رو به پایین
    private static final float NOCLIP_FLY_SPEED = 900f; // سرعت بیشتر حرکت در حالت نوکلیپ

    // متغیرهای سیستم سول
    private static final int MAX_SOUL = 99;
    private int currentSoul = 0;

    private static final int MAX_NOTCHES = 3;
    private Set<CharmType> activeCharms = new HashSet<>();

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
    private float dashCooldownTimer = 0f;
    private float attackCooldownTimer = 0f;
    private float knockbackTimer = 0f;
    private float deathTimer = 0f;

    // متغیرهای سیستم فوکوس
    private float focusTimer = 0f;
    private boolean isFocusButtonHeld = false;

    private Rectangle knightHitBox = new Rectangle(position.x, position.y, 125, 160);
    private Vector2 lastSafePosition = new Vector2();
    private float spellCastTimer = 0f;
    private float reviveTimer = 0f;


    private HollowKnight(Vector2 position) {
        super(8, position); // فرض بر این است که خون مکس شوالیه ۵ است
    }

    private float getAppropriateSpeed() {
        // چیت نوکلیپ: سرعت حرکت بیشتر از حالت عادی
        if (Game.getInstance().isNoclip()) {
            return NOCLIP_FLY_SPEED;
        }
        return RUN_SPEED;
    }

    public void moveInDirection(Direction dir) {
        this.direction = dir;
        this.isMovingHorizontally = true;

        if (isOnGround() && velocity.y <= 0) {
            movementState = getAppropriateSpeed() == RUN_SPEED ? MovementState.RUN : MovementState.WALK;
        }
    }

    public boolean castSpell() {
        if (actionState != ActionState.NONE || currentSoul < 33) {
            return false;
        }

        currentSoul -= 33;
        actionState = ActionState.CAST_SPELL;
        spellCastTimer = 0.4f;
        velocity.set(0, 0);

        return true;
    }

    public void stopHorizontalMovement() {
        this.isMovingHorizontally = false;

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
            if (actionState != ActionState.DASH) {
                if (velocity.y > 0) {
                    if (movementState != MovementState.DOUBLE_JUMP) {
                        movementState = MovementState.JUMP;
                    }
                }
                else if (velocity.y < 0) {
                    movementState = MovementState.FALL;
                }
            }
        }
    }

    public void normalMoving() {
        if (knockbackTimer > 0 || actionState == ActionState.DASH) return;

        if (isMovingHorizontally) {
            applyHorizontalMovement(direction, velocity, getAppropriateSpeed());
        } else {
            velocity.x = 0;
        }
    }

    public void initiateJump() {
        if (isOnGround()) {
            velocity.y = JUMP_VELOCITY;
            movementState = MovementState.JUMP;
            canDoubleJump = true;
        }
        else if (canDoubleJump) {
            velocity.y = DOUBLE_JUMP_VELOCITY;
            movementState = MovementState.DOUBLE_JUMP;
            canDoubleJump = false;
        }
    }

    public void stopJump() {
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
        if (!canDash || dashCooldownTimer > 0 || direction == null) {
            return;
        }

        canDash = false;
        actionState = ActionState.DASH;
        dashTimer = 0.25f;

        // 🌟 اعمال چارم Dashmaster
        dashCooldownTimer = hasCharm(CharmType.DASHMASTER) ? 0.5f : 1.0f;

        velocity.y = 0;
        velocity.x = direction == Direction.RIGHT ? DASH_SPEED : -DASH_SPEED;
    }

    @Override
    public void attack() {
        startAttack(ActionState.ATTACK);
    }

    /** ضربه رو به بالا (بالا + X) */
    public void attackUp() {
        startAttack(ActionState.ATTACK_UP);
    }

    /** ضربه رو به پایین (پایین + X) — روی هوا امکان پوگو دارد */
    public void attackDown() {
        startAttack(ActionState.ATTACK_DOWN);
    }

    /** منطق مشترک هر سه نوع ضربه شمشیر */
    private void startAttack(ActionState attackState) {
        if (direction == null || attackCooldownTimer > 0) {
            return;
        }

        actionState = attackState;

        // 🌟 اعمال چارم Quick Slash
        if (hasCharm(CharmType.QUICK_SLASH)) {
            attackTimer = 0.25f;
            attackCooldownTimer = 0.3f;
        } else {
            attackTimer = 0.5f;
            attackCooldownTimer = 0.55f;
        }
        EventManager.getInstance().notify(EventType.KNIGHT_ATTACK, null);
    }

    /** آیا شوالیه در حال یکی از سه نوع ضربه شمشیر است؟ */
    public boolean isAttacking() {
        return actionState == ActionState.ATTACK ||
            actionState == ActionState.ATTACK_UP ||
            actionState == ActionState.ATTACK_DOWN;
    }

    /** پوگو فقط وقتی معنا دارد که ضربه رو به پایین روی هوا زده شود */
    public boolean isPogoSlashing() {
        return actionState == ActionState.ATTACK_DOWN && !isOnGround();
    }

    /** پرش پوگو: پرتاب به بالا و ریست شدن محدودیت دش و دابل‌جامپ */
    public void pogoBounce() {
        velocity.y = POGO_BOUNCE_VELOCITY;
        canDoubleJump = true;
        canDash = true;
        movementState = MovementState.JUMP;
    }

    /**
     * هیت‌باکس شمشیر بر اساس نوع ضربه:
     * عادی ← روبروی شوالیه، رو به بالا ← کمی بالای سر، رو به پایین ← کمی پایین‌تر از پاها
     */
    public Rectangle buildNailHitbox(float range) {
        if (actionState == ActionState.ATTACK_UP) {
            return new Rectangle(knightHitBox.x, knightHitBox.y + knightHitBox.height, knightHitBox.width, range);
        }
        if (actionState == ActionState.ATTACK_DOWN) {
            return new Rectangle(knightHitBox.x, knightHitBox.y - range, knightHitBox.width, range);
        }

        float attackStartX = (direction == Direction.RIGHT)
            ? knightHitBox.x + knightHitBox.width
            : knightHitBox.x - range;

        return new Rectangle(attackStartX, knightHitBox.y, range, knightHitBox.height);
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

    public void hasHitted() {
        actionState = ActionState.HIT;
        hitTimer = 0.2f;
        knockbackTimer = 0.25f;

        float knockbackForce = 450f;
        if (direction == Direction.RIGHT) {
            velocity.x = -knockbackForce;
        } else {
            velocity.x = knockbackForce;
        }
        velocity.y = 400f;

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

        // مدیریت تایمر احیا برای افکت بصری خالی شدن و پر شدن دوباره ماسک
        if (reviveTimer > 0) {
            reviveTimer -= delta;
            if (reviveTimer <= 0) {
                hp = 1;
            }
        }

        updateTimers(delta);
        updateAction(delta);
        updateCombat(delta);
        updateMovement(delta);

        knightHitBox.set(position.x, position.y, 125, 160);
    }

    private void updateTimers(float delta) {
        if (dashCooldownTimer > 0) dashCooldownTimer -= delta;
        if (attackCooldownTimer > 0) attackCooldownTimer -= delta;
    }

    public void updateMovement(float delta) {
        if (Game.getInstance().isNoclip()) {
            updateNoclipMovement();
            return;
        }

        updateAirTransitions();

        switch (movementState) {
            case FALL -> fall(delta);
            case JUMP, DOUBLE_JUMP -> jump(delta);
            case WALK, RUN -> normalMoving();
            case IDLE -> idle();
        }
    }

    // ==========================================
    // پرواز آزاد در حالت چیت نوکلیپ
    // ==========================================

    /** در نوکلیپ انیمیشن‌های حرکتی غیرفعال‌اند (همیشه IDLE) و فقط جابه‌جایی ساده انجام می‌شود */
    private void updateNoclipMovement() {
        movementState = MovementState.IDLE;

        if (isMovingHorizontally) {
            applyHorizontalMovement(direction, velocity, NOCLIP_FLY_SPEED);
        } else {
            velocity.x = 0;
        }
    }

    public void flyUp() {
        velocity.y = NOCLIP_FLY_SPEED;
    }

    public void flyDown() {
        velocity.y = -NOCLIP_FLY_SPEED;
    }

    public void stopVerticalFlight() {
        velocity.y = 0f;
    }

    public void updateAction(float delta) {
        if (knockbackTimer > 0) {
            knockbackTimer -= delta;
        }
        updateDash(delta);
        updateFocus(delta);

        if (actionState == ActionState.CAST_SPELL) {
            velocity.x = 0;
            spellCastTimer -= delta;
            if (spellCastTimer <= 0f) {
                actionState = ActionState.NONE;
            }
        }
    }

    private void updateDash(float delta) {
        if (actionState != ActionState.DASH) return;

        dashTimer -= delta;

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
        if (!isAttacking()) return;

        attackTimer -= delta;
        if (attackTimer <= 0f) {
            actionState = ActionState.NONE;
        }
    }

    public void addSoul(int amount) {
        currentSoul += amount;
        if (currentSoul > MAX_SOUL) {
            currentSoul = MAX_SOUL;
        }
        EventManager.getInstance().notify(EventType.SOUL_GAIN, null);
    }

    public void startFocus() {
        if (actionState != ActionState.NONE || !isOnGround()) return;

        velocity.x = 0;
        actionState = ActionState.FOCUS;
        isFocusButtonHeld = true;

        EventManager.getInstance().notify(EventType.FOCUS_START, null);
        // 🌟 اعمال چارم Quick Focus
        focusTimer = hasCharm(CharmType.QUICK_FOCUS) ? 0.8f : 1.5f;
    }

    public void setFocusButtonHeld(boolean held) {
        this.isFocusButtonHeld = held;
    }

    private void updateFocus(float delta) {
        if (actionState != ActionState.FOCUS) return;

        velocity.x = 0;

        focusTimer -= delta;
        if (focusTimer <= 0f) {

            if (currentSoul >= 22 && getHp() < 8) { // فرض بر ۵ بودن مکس خون
                currentSoul -= 22;
                hp++;
                System.out.println("Healed! HP: " + getHp() + ", SOUL: " + currentSoul);
            }

            if (isFocusButtonHeld) {
                // 🌟 ریست تایمر با لحاظ چارم
                focusTimer = hasCharm(CharmType.QUICK_FOCUS) ? 0.8f : 1.5f;
            } else {
                actionState = ActionState.NONE;
            }
        }
    }

    // ==========================================
    // 🌟 سیستم تجهیز و استخراج چارم‌ها
    // ==========================================

    public boolean equipCharm(CharmType charm) {
        if (activeCharms.contains(charm)) return true;

        if (activeCharms.size() < MAX_NOTCHES) {
            activeCharms.add(charm);
            return true;
        }
        return false;
    }

    public boolean castUpwardSpell() {
        if (actionState != ActionState.NONE || currentSoul < 33) {
            return false;
        }

        currentSoul -= 33;
        actionState = ActionState.CAST_SPELL;
        spellCastTimer = 0.6f; // مدت زمان این جادو بیشتر است
        velocity.set(0, 0); // 🌟 توقف کامل حرکت افقی و عمودی (برای وسط هوا)

        return true;
    }
    // 🌟 متد اول: دمیج محیطی
    public void takeDamage(int damage) {
        if (Game.getInstance().isGodMode()) return;
        if (actionState == ActionState.HIT || actionState == ActionState.DEAD) return;

        startHitFlash(); // چشمک زدن اسپرایت بعد از ضربه خوردن
        decreaseHp(damage);

        if (getHp() <= 0) {
            if (Game.getInstance().isEmergencyHealArmed()) {
                hp = 0; // 🌟 ماسک واقعاً خالی می‌شود تا گرافیک آپدیت شود
                reviveTimer = 0.4f; // 🌟 0.4 ثانیه مکث دراماتیک
                Game.getInstance().setEmergencyHealArmed(false);
                return;
            } else {
                die();
                return;
            }
        }
        EventManager.getInstance().notify(EventType.TAKE_DAMAGE, null);
    }

    // 🌟 متد دوم: دمیج دشمن (با جهت)
    public void takeDamage(int damage, float sourceX) {
        if (Game.getInstance().isGodMode()) return;
        if (actionState == ActionState.HIT || actionState == ActionState.DEAD) return;

        startHitFlash(); // چشمک زدن اسپرایت بعد از ضربه خوردن
        decreaseHp(damage);

        if (getHp() <= 0) {
            if (Game.getInstance().isEmergencyHealArmed()) {
                hp = 0; // 🌟 ماسک خالی می‌شود
                reviveTimer = 0.4f; // 🌟 روشن کردن تایمر
                Game.getInstance().setEmergencyHealArmed(false);
                hasHitted(sourceX); // شوالیه همچنان به عقب پرت می‌شود
                return;
            } else {
                die();
                return;
            }
        }
        EventManager.getInstance().notify(EventType.TAKE_DAMAGE, null);
        hasHitted(sourceX);
    }

    public void hasHitted(float sourceX) {
        actionState = ActionState.HIT;
        hitTimer = 0.2f;
        knockbackTimer = 0.25f;

        float knockbackForce = 450f;
        float knightCenterX = position.x + (knightHitBox.width / 2f);

        // اگر منبع دمیج (دشمن) سمت چپِ شوالیه بود، شوالیه به راست پرتاب شود
        if (sourceX < knightCenterX) {
            velocity.x = knockbackForce;
        }
        // در غیر این صورت به چپ پرتاب شود
        else {
            velocity.x = -knockbackForce;
        }

        velocity.y = 400f;
        movementState = MovementState.JUMP;
    }

    public void unequipCharm(CharmType charm) {
        activeCharms.remove(charm);
    }

    public boolean hasCharm(CharmType charm) {
        return activeCharms.contains(charm);
    }

    public int getUsedNotches() {
        return activeCharms.size();
    }

    // 🌟 متدهای داینامیک برای دمیج و سول (مورد استفاده در CollisionService)
    public int getNailDamage() {
        return hasCharm(CharmType.UNBREAKABLE_STRENGTH) ? 2 : 1;
    }

    public int getSoulGain() {
        return hasCharm(CharmType.SOUL_CATCHER) ? 22 : 11; // تغییر به 22 طبق درخواست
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

    public void saveSafePosition(float x, float y) {
        this.lastSafePosition.set(x, y);
    }
    public Vector2 getLastSafePosition() {
        return this.lastSafePosition;
    }

    public int getSoul() { return currentSoul; }
    public int getMaxSoul() { return MAX_SOUL; }
    public void setSoul(int amount) {this.currentSoul = amount;}

    public void setActionState(ActionState actionState) {
        this.actionState = actionState;
    }
}
