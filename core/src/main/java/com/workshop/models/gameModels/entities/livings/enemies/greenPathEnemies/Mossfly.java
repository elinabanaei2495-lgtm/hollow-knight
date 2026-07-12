package com.workshop.models.gameModels.entities.livings.enemies.greenPathEnemies;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.services.PhysicState;


public class Mossfly extends Enemy {

    private static final float VISION_RANGE = 550f;
    private static final float FLY_SPEED = 250f;
    private static final float TAKE_OFF_DURATION = 0.5f;
    private static final float OBSTACLE_BOUNCE_DURATION = 0.3f;
    private static final float CHASE_STOP_DISTANCE = 10f;
    private static final float CHASE_TARGET_HEIGHT_OFFSET = 20f;
    private static final float KNOCKBACK_HORIZONTAL = 120f;
    private static final float KNOCKBACK_VERTICAL = 50f;

    private Vector2 knightPosition;
    private boolean hasSpottedKnight = false;

    private float takeOffTimer = 0f;
    private float obstacleBounceTimer = 0f;

    public Mossfly(Vector2 position) {
        super(2, position);
    }


    public void updateKnightPosition(Vector2 knightPosition) {
        this.knightPosition = knightPosition;
    }

    @Override
    protected void enemyAI(float delta) {
        if (state == EnemyState.DEAD || state == EnemyState.HIT) {
            return;
        }

        if (takeOffTimer > 0) {
            takeOffTimer -= delta;
        }


        if (handleObstacleBounce(delta)) {
            return;
        }

        if (state == EnemyState.NORMAL_MOVING) {
            normalMoving();
            if (canSeeKnight()) {
                beforeAttacking();
            }
        } else if (state == EnemyState.MOVING_TOWARD_KNIGHT) {

            if (takeOffTimer <= 0 && knightPosition != null) {
                chaseKnight();
            }
        }
    }

    @Override
    protected void normalMoving() {
        velocity.set(0, 0);
    }


    public boolean isAffectedByGravity() {
        return state == EnemyState.DYING|| state == EnemyState.DEAD;
    }


    @Override
    protected void beforeAttacking() {
        hasSpottedKnight = true;
        state = EnemyState.MOVING_TOWARD_KNIGHT;
        takeOffTimer = TAKE_OFF_DURATION;
        velocity.set(40f, 260f);
    }

    private boolean canSeeKnight() {
        if (knightPosition == null) {
            return false;
        }
        return position.dst(knightPosition) <= VISION_RANGE;
    }

    private void chaseKnight() {
        Vector2 target = new Vector2(knightPosition.x, knightPosition.y + CHASE_TARGET_HEIGHT_OFFSET);

        if (position.dst(target) > CHASE_STOP_DISTANCE) {
            Vector2 direction = target.sub(position).nor();
            velocity.set(direction.scl(FLY_SPEED));
        } else {
            velocity.set(0, 0);
        }
    }

    private boolean handleObstacleBounce(float delta) {
        if (obstacleBounceTimer > 0) {
            obstacleBounceTimer -= delta;
            return true;
        }

        float bounceSpeed = FLY_SPEED * 0.7f;
        boolean bounced = false;

        if (activePhysicStates.contains(PhysicState.WALL_RIGHT)) {
            velocity.x = -bounceSpeed;
            bounced = true;
        } else if (activePhysicStates.contains(PhysicState.WALL_LEFT)) {
            velocity.x = bounceSpeed;
            bounced = true;
        }

        if (activePhysicStates.contains(PhysicState.CEILING)) {
            velocity.y = -bounceSpeed;
            bounced = true;
        } else if (activePhysicStates.contains(PhysicState.GROUND)) {
            velocity.y = bounceSpeed;
            bounced = true;
        }

        if (bounced) {
            obstacleBounceTimer = OBSTACLE_BOUNCE_DURATION;
            return true;
        }
        return false;
    }


    @Override
    public void updateAttack(float delta) {
        if (state != EnemyState.ATTACKING) {
            return;
        }

        attackTimer -= delta;
        if (attackTimer <= 0f) {
            state = hasSpottedKnight ? EnemyState.MOVING_TOWARD_KNIGHT : EnemyState.NORMAL_MOVING;
        }
    }


    @Override
    protected void updateHit(float delta) {
        if (state != EnemyState.HIT) {
            return;
        }

        hitTimer -= delta;
        if (hitTimer <= 0f) {
            state = hasSpottedKnight ? EnemyState.MOVING_TOWARD_KNIGHT : EnemyState.NORMAL_MOVING;
        }
    }


    @Override
    public void collideWithKnight(Vector2 knightPosition) {
        super.collideWithKnight(knightPosition);
        if (state != EnemyState.ATTACKING) {
            return;
        }

        float directionSign = (position.x > knightPosition.x) ? 1f : -1f;
        velocity.set(directionSign * KNOCKBACK_HORIZONTAL, KNOCKBACK_VERTICAL);
    }


    @Override
    public void hasHitted() {
        if (knightPosition != null) {
            float directionSign = (position.x > knightPosition.x) ? 1f : -1f;
            velocity.set(directionSign * KNOCKBACK_HORIZONTAL, KNOCKBACK_VERTICAL);
        }
    }


    @Override
    public void reAlive() {
        super.reAlive();
        hasSpottedKnight = false;
        takeOffTimer = 0f;
        obstacleBounceTimer = 0f;
        velocity.set(0, 0);
    }
}
