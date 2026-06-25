package com.workshop.models.gameModels.entities.livings.enemies;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.Moveable;
import com.workshop.models.gameModels.entities.livings.CombatLiving;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.worlds.Room;

public abstract class Enemy extends CombatLiving implements Moveable {

    protected EnemyState state = EnemyState.NORMAL_MOVING;
    protected Vector2 velocity = new Vector2();
    private Room room;

    protected Rectangle enemyHitBox = new Rectangle(position.x, position.y, 30, 40);

    public Enemy(int firstHp, Vector2 position,Room room) {
        super(firstHp, position);
        this.room=room;
    }

    @Override
    public void attack() {
        if (state == EnemyState.HIT || state == EnemyState.DEAD) {
            return;
        }
        state = EnemyState.ATTACKING;
        attackTimer = 0.4f;

        if (velocity.x != 0) {
            velocity.x = -Math.signum(velocity.x) * 100f;
        }
    }

    @Override
    public void updateAttack(float delta) {
        if (state != EnemyState.ATTACKING) return;
        attackTimer -= delta;
        if (attackTimer <= 0f) {
            state = EnemyState.NORMAL_MOVING;
        }
    }

    @Override
    public void takeDamage(int damage) {
        if (state == EnemyState.HIT || state == EnemyState.DEAD) return;

        decreaseHp(damage);
        if (getHp() <= 0) {
            state = EnemyState.DEAD;
            velocity.set(0, 0);
            return;
        }

        state = EnemyState.HIT;
        hitTimer = 0.4f;
        hasHitted();
    }

    @Override
    protected void updateHit(float delta) {
        if (state != EnemyState.HIT) return;
        hitTimer -= delta;
        if (hitTimer <= 0f) {
            state = EnemyState.NORMAL_MOVING;
        }
    }

    public final void update(float delta) {
        if (state == EnemyState.DEAD) return;

        enemyAI(delta);
        updateCombat(delta);

        // آپدیت کردن جایگاه هیت‌باکس با موقعیت جدیدی که PhysicsService در فریم قبل به ما داده است
        enemyHitBox.set(position.x, position.y, 30, 40);
    }

    @Override
    public void hasHitted() {
        //go back
    }

    public void collideWithKnight(Vector2 knightPosition) {
        if (state == EnemyState.HIT || state == EnemyState.DEAD || state == EnemyState.ATTACKING) {
            return;
        }
        state = EnemyState.ATTACKING;
        attackTimer = 0.4f;
    }

    public boolean isFacingRight(){
        return velocity.x < 0;
    }

    protected abstract void normalMoving();
    protected abstract void enemyAI(float delta);
    protected abstract void beforeAttacking();

    public Rectangle getEnemyHitBox() { return enemyHitBox; }
    public Vector2 getVelocity() { return velocity; }
    public EnemyState getState() { return state; }

    public void die (){
        hp=0;
        state= EnemyState.DEAD;
        room.getDeadCorpses().add(this);
    }

    public void reAlive(){
        hp= firstHp;
        state=EnemyState.NORMAL_MOVING;
    }

}
