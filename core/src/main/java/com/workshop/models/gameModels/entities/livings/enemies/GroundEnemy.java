package com.workshop.models.gameModels.entities.livings.enemies;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.services.PhysicState;

public abstract class GroundEnemy extends Enemy {

    protected float speed = 200f;
    protected Direction currentDirection = Direction.RIGHT;

    public GroundEnemy(int firstHp, Vector2 position) {
        super(firstHp, position);
    }

    @Override
    protected void beforeAttacking() {}

    @Override
    public void collideWithKnight(Vector2 knightPosition) {
        super.collideWithKnight(knightPosition);

        if (state != EnemyState.ATTACKING) return;

        if (this.position.x > knightPosition.x) {
            velocity.x = 100f;
        } else {
            velocity.x = -100f;
        }
    }

    @Override
    protected void normalMoving() {
        applyHorizontalMovement(currentDirection, velocity, speed);
    }

    @Override
    protected void enemyAI(float delta) {
        if (state == EnemyState.DEAD || state == EnemyState.HIT) return;

        // هوش مصنوعی خواندن فیزیک محیط: دور زدن در صورت برخورد با دیوار
        if (currentDirection == Direction.RIGHT && activePhysicStates.contains(PhysicState.WALL_RIGHT)) {
            reverseDirection();
        } else if (currentDirection == Direction.LEFT && activePhysicStates.contains(PhysicState.WALL_LEFT)) {
            reverseDirection();
        }

        if (state == EnemyState.NORMAL_MOVING) {
            normalMoving();
        }
    }

    public void reverseDirection() {
        if (currentDirection == Direction.RIGHT) {
            currentDirection = Direction.LEFT;
        } else {
            currentDirection = Direction.RIGHT;
        }
    }

    @Override
    public void hasHitted() {
        float knockbackForce = 150f;
        if (currentDirection == Direction.RIGHT) {
            velocity.x = -knockbackForce;
        } else {
            velocity.x = knockbackForce;
        }
        state = EnemyState.HIT;
    }
}
