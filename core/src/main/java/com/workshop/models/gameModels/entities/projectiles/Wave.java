package com.workshop.models.gameModels.entities.projectiles;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.enums.Direction;

public class Wave extends Projectile {

    private final float acceleration;

    public Wave(Vector2 position, Direction direction) {

        super(position, (direction == Direction.RIGHT) ? 150f : -150f,
            2,
            false,
            200f,
            150f
        );


        this.acceleration = (direction == Direction.RIGHT) ? 300f : -300f;
    }

    @Override
    public void applyMovement(float delta) {

        velocity += acceleration * delta;

        super.applyMovement(delta);
    }
}
