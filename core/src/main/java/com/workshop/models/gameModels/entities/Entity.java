package com.workshop.models.gameModels.entities;

import com.badlogic.gdx.math.Vector2;

public class Entity {
    protected Vector2 position;

    public Entity(Vector2 position) {
        this.position = position;
    }

    public Vector2 getPosition() {
        return position;
    }

    public void setPosition(Vector2 position) {
        this.position = position;
    }
}
