package com.workshop.models.gameModels.entities.livings.falseKnight;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.enums.EventType;
import com.workshop.models.gameModels.entities.Moveable;
import com.workshop.models.gameModels.entities.livings.CombatLiving;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.projectiles.Wave;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.services.PhysicState;
import com.workshop.services.eventManagers.EventManager;

public class FalseKnight extends CombatLiving implements Moveable {

    private FalseKnightState state;
    private final Vector2 velocity = new Vector2();
    private Direction direction = Direction.LEFT;

    private final Rectangle bodyHitBox;
    private final Rectangle maceHitBox;

    private Vector2 knightPosition;
    private float decisionTimer = 0f;
    private float decisionCooldown = 1.0f;
    private boolean isPhaseTwo = false;

    private int comboDamageReceived = 0;
    private float comboTimer = 0f;
    private float stunDurationTimer = 0f;

    private static final int MAX_HP = 100;

    private boolean hasSpawnedWave = false;
    private Room currentRoom;

    // متغیر groundY حذف شد
    public FalseKnight(Vector2 position) {
        super(MAX_HP, position);
        this.state = FalseKnightState.IDLE;
        this.bodyHitBox = new Rectangle(position.x, position.y, 220, 300);
        this.maceHitBox = new Rectangle();
    }

    public void setRoom(Room room) {
        this.currentRoom = room;
    }

    public void updateKnightPosition(Vector2 knightPosition) {
        this.knightPosition = knightPosition;
    }

    public void update(float delta) {
        if (state == FalseKnightState.DEAD) return;

        if (comboTimer > 0) {
            comboTimer -= delta;
            if (comboTimer <= 0) comboDamageReceived = 0;
        }

        // --- هوش فیزیکی جدید: واکنش به محیط ---
        checkEnvironment();

        if (state != FalseKnightState.STUNNED && state != FalseKnightState.STUNNED_HIT
            && state != FalseKnightState.HIT
            && state != FalseKnightState.MACE_SLAM_TO_KNIGHT
            && state != FalseKnightState.MACE_SLAM_TO_FLOOR
            && state != FalseKnightState.LEAP) {
            falseKnightAI(delta);
        }

        updateStatePhysics();
        updateCombat(delta);

        // خط دستی position.mulAdd به طور کامل حذف شد.
        // هیت‌باکس‌ها بر اساس جایگاهی که موتور فیزیک تنظیم کرده آپدیت می‌شوند
        bodyHitBox.setPosition(position.x, position.y);
        updateMaceHitBox();
    }

    private void checkEnvironment() {
        // ۱. چک کردن فرود آمدن از پرش
        if (state == FalseKnightState.LEAP) {
            // چک می‌کنیم آیا فیزیک اعلام کرده که روی زمین هستیم و در حال سقوطیم
            if (activePhysicStates.contains(PhysicState.GROUND) && velocity.y <= 0) {
                velocity.y = 0;
                velocity.x = 0; // توقف حرکت افقی هنگام فرود
                state = FalseKnightState.IDLE;
            }
        }

        // ۲. چک کردن برخورد به دیوار هنگام شارژ کردن
        if (state == FalseKnightState.CHARGE_RUN) {
            boolean hitWall = (direction == Direction.RIGHT && activePhysicStates.contains(PhysicState.WALL_RIGHT)) ||
                (direction == Direction.LEFT && activePhysicStates.contains(PhysicState.WALL_LEFT));
            if (hitWall) {
                state = FalseKnightState.IDLE;
                velocity.x = 0;
            }
        }
    }

    private void updateStatePhysics() {
        if (state == FalseKnightState.IDLE ||
            state == FalseKnightState.HIT ||
            state == FalseKnightState.STUNNED ||
            state == FalseKnightState.STUNNED_HIT ||
            state == FalseKnightState.MACE_SLAM_TO_KNIGHT ||
            state == FalseKnightState.MACE_SLAM_TO_FLOOR) {

            velocity.x = 0;
        }
        else if (state == FalseKnightState.CHARGE_RUN) {
            float chargeSpeed = isPhaseTwo ? 360f : 220f;
            applyHorizontalMovement(direction, velocity, chargeSpeed);
        }
    }

    private void falseKnightAI(float delta) {
        if (knightPosition == null) return;

        direction = (knightPosition.x > this.position.x) ? Direction.RIGHT : Direction.LEFT;

        decisionTimer -= delta;
        if (decisionTimer <= 0f) {
            chooseNextMove();
            decisionTimer = decisionCooldown;
        }
    }

    private void chooseNextMove() {
        // ۱. محاسبه هوشمندانه‌ی فاصله افقی (از مرکز تا مرکز)
        float bossCenterX = this.position.x + (bodyHitBox.width / 2f);
        float knightCenterX = knightPosition.x + 30f; // فرض بر اینکه عرض شوالیه حدود ۶۰ پیکسل است

        // قدر مطلق تفاضل ایکس‌ها = فاصله افقی دقیق
        float distance = Math.abs(bossCenterX - knightCenterX);

        float rand = MathUtils.random();

        // واکنش دفاعی در صورت اسپم شدن ضربات
        if (comboDamageReceived >= 3) {
            executeDefensiveLeap();
            return;
        }

        // ۲. حالا چون فاصله از مرکز است، عدد ۲۰۰ (حدوداً معادل نصف عرض باس + کمی فاصله) منطقی‌ترین عدد برای ضربه نزدیک است
        if (distance < 200f) {
            if (rand < 0.7f) {
                executeMaceSlamToKnight();
            } else {
                executeOffensiveLeap();
            }
        }
        else if (distance >= 200f && distance <= 450f) { // فاصله متوسط
            if (isPhaseTwo) {
                if (rand < 0.4f) {
                    executeMaceSlamToFloor();
                } else if (rand < 0.8f) {
                    executeOffensiveLeap();
                } else {
                    state = FalseKnightState.CHARGE_RUN;
                }
            } else {
                if (rand < 0.7f) {
                    executeOffensiveLeap();
                } else {
                    state = FalseKnightState.CHARGE_RUN;
                }
            }
        }
        else { // فاصله خیلی دور
            if (rand < 0.7f) {
                state = FalseKnightState.CHARGE_RUN;
            } else {
                executeOffensiveLeap();
            }
        }
    }
    private void updateMaceHitBox() {
        if (state == FalseKnightState.MACE_SLAM_TO_KNIGHT || state == FalseKnightState.MACE_SLAM_TO_FLOOR) {
            float maceRange = 65f;
            if (direction == Direction.RIGHT) {
                maceHitBox.set(position.x + 100, position.y + 10, maceRange, 60);
            } else {
                maceHitBox.set(position.x - maceRange, position.y + 10, maceRange, 60);
            }
        } else {
            maceHitBox.set(0, 0, 0, 0);
        }
    }

    private void executeMaceSlamToKnight() {
        state = FalseKnightState.MACE_SLAM_TO_KNIGHT;
        attackTimer = 0.9f;
    }

    private void executeMaceSlamToFloor() {
        state = FalseKnightState.MACE_SLAM_TO_FLOOR;
        attackTimer = 1.2f;
        hasSpawnedWave = false;
    }

    private void executeOffensiveLeap() {
        state = FalseKnightState.LEAP;
        velocity.y = 1000f;
        float forwardSpeed = isPhaseTwo ? 300f : 250f;
        applyHorizontalMovement(direction, velocity, forwardSpeed);
    }

    private void executeDefensiveLeap() {
        state = FalseKnightState.LEAP;
        velocity.y = 700f;
        float backwardSpeed = 160f;
        applyHorizontalMovement(direction, velocity, -backwardSpeed);
        comboDamageReceived = 0;
    }

    @Override
    public void takeDamage(int damage) {
        if (state == FalseKnightState.DEAD) return;

        startHitFlash(); // چشمک زدن اسپرایت باس بعد از ضربه خوردن

        if (state == FalseKnightState.STUNNED || state == FalseKnightState.STUNNED_HIT) {
            decreaseHp(damage);
            if (getHp() <= 0) {
                state = FalseKnightState.DEAD;
                velocity.set(0, 0);
            } else {
                state = FalseKnightState.STUNNED_HIT;
                hitTimer = 0.1f;
            }
            EventManager.getInstance().notify(EventType.TAKE_DAMAGE, null);
            return;
        }

        decreaseHp(damage);
        comboDamageReceived++;
        comboTimer = 1.2f;

        if (getHp() <= 0) {
            state = FalseKnightState.DEAD;
            velocity.set(0, 0);
            return;
        }

        if (getHp() <= MAX_HP / 2 && !isPhaseTwo) {
            state = FalseKnightState.STUNNED;
            stunDurationTimer = 3.5f;
            return;
        }

        if (state != FalseKnightState.LEAP) {
            state = FalseKnightState.HIT;
            hitTimer = 0.15f;
        }
    }

    @Override
    protected void updateHit(float delta) {
        if (state == FalseKnightState.HIT) {
            hitTimer -= delta;
            if (hitTimer <= 0f) {
                state = FalseKnightState.IDLE;
            }
        }
        else if (state == FalseKnightState.STUNNED || state == FalseKnightState.STUNNED_HIT) {
            stunDurationTimer -= delta;

            if (state == FalseKnightState.STUNNED_HIT) {
                hitTimer -= delta;
                if (hitTimer <= 0f) {
                    state = FalseKnightState.STUNNED;
                }
            }

            if (stunDurationTimer <= 0f) {
                isPhaseTwo = true;
                decisionCooldown = 0.70f;
                state = FalseKnightState.IDLE;
            }
        }
    }

    @Override
    protected void updateAttack(float delta) {
        if (state != FalseKnightState.MACE_SLAM_TO_KNIGHT && state != FalseKnightState.MACE_SLAM_TO_FLOOR) {
            return;
        }

        attackTimer -= delta;

        if (state == FalseKnightState.MACE_SLAM_TO_FLOOR && attackTimer <= 0.5f && !hasSpawnedWave) {
            // جایگزینی position.y با groundY به جای مختصات استاتیک قدیمی
            Vector2 spawnPos = new Vector2(
                direction == Direction.RIGHT ? position.x + 100 : position.x - 40,
                position.y
            );

            if (currentRoom != null) {
                currentRoom.spawnProjectile(new Wave(spawnPos, direction));
            }

            hasSpawnedWave = true;
        }

        if (attackTimer <= 0f) {
            state = FalseKnightState.IDLE;
        }
    }

    public void forcePhaseTwo() {
        this.isPhaseTwo = true;
        this.decisionCooldown = 0.70f;
    }

    @Override public void attack() {}
    @Override protected void hasHitted() {}

    public Rectangle getBodyHitBox() { return bodyHitBox; }
    public Rectangle getMaceHitBox() { return maceHitBox; }
    public FalseKnightState getFalseKnightState() { return state; }
    public Direction getDirection() { return direction; }

    public Vector2 getVelocity() {
        return velocity;
    }


}
