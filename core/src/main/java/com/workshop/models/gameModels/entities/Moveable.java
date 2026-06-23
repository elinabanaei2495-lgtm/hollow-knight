package com.workshop.models.gameModels.entities;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.enums.Direction;

public interface Moveable {

    default void applyHorizontalMovement(Direction direction,Vector2 velocity,float speed) {

        if(direction == null) {
            velocity.x = 0;
            return;
        }
        moveHorizontal(direction, velocity, speed);

    }

    private void moveHorizontal(Direction direction,Vector2 velocity,float speed) {

        velocity.x =
            (float) (direction == Direction.RIGHT
                            ? speed
                            : -speed);
    }


}
