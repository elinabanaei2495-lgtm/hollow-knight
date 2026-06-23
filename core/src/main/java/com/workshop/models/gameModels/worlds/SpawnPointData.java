package com.workshop.models.gameModels.worlds;

import com.badlogic.gdx.math.Vector2;

public class SpawnPointData {
    public final Vector2 position;
    public final String creatureType;

    public SpawnPointData(float x, float floatY, String creatureType) {
        this.position = new Vector2(x, floatY);
        this.creatureType = creatureType;
    }
}
