package com.workshop.models.gameModels.entities.projectiles;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.enums.Direction;

public class VengefulSpirit extends Projectile {

    public VengefulSpirit(Vector2 position, Direction direction) {

        super(
            position,
            direction == Direction.RIGHT ? 900f : -900f,
            3,
            true,
            110,
            70
        );


        this.isPiercing = true;
    }
}
