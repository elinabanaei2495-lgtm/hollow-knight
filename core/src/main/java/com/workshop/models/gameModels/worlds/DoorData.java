package com.workshop.models.gameModels.worlds;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class DoorData {

    public final Rectangle hitBox;
    public final String name;
    public final String targetWorldName;
    public final String targetRoomId;
    public final String targetDoorName;
    public final Vector2 spawnPoint;

    public DoorData(float x, float y, float width, float height, String name,
                    String targetWorldName, String targetRoomId, String targetDoorName,
                    Vector2 spawnPoint) {

        this.hitBox = new Rectangle(x, y, width, height);
        this.name = name;
        this.targetWorldName = targetWorldName;
        this.targetRoomId = targetRoomId;
        this.targetDoorName = targetDoorName;
        this.spawnPoint = spawnPoint;
    }
}
