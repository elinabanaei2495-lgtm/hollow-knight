package com.workshop.models.gameModels.entities.projectiles;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.models.gameModels.entities.Moveable;


public abstract class Projectile extends Entity implements Moveable {

    private final Rectangle hitbox;
    protected float velocity;
    private int damage;
    private boolean isActive;

    // اگر true باشه یعنی شوالیه شلیک کرده، اگر false باشه یعنی دشمن شلیک کرده
    private final boolean isFriendly;

    public Projectile(Vector2 position, float speed, int damage, boolean isFriendly, float width, float height) {
        super(position);
        this.velocity = speed;
        this.damage = damage;
        this.isFriendly = isFriendly;
        this.isActive = true;
        this.hitbox = new Rectangle(position.x, position.y, width, height);
    }
    // اینی که اگه به مانع خورد برگرده بعد کامل شدن مپ اضاقه شه


    public void applyMovement(float delta){
        position.x += velocity * delta;
    }



    public void update( float delta){
        if (!isActive) return;
        applyMovement(delta);
        hitbox.setPosition(position.x, position.y);
    }

    public boolean isFriendly() { return isFriendly; }
    public void deactivate() { this.isActive = false; }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public int getDamage() {
        return damage;
    }

    public boolean isActive() {
        return isActive;
    }
}
