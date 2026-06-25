package com.workshop.models.gameModels.worlds;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class DoorData {

    public final Rectangle hitBox;
    public final String targetWorldName;
    public final String targetRoomId;
    public final Vector2 targetSpawnPoint;

    public DoorData(float x, float y, float width, float height, String targetWorldName, String targetRoomId, float targetSpawnX, float targetSpawnY) {
        this.hitBox = new Rectangle(x, y, width, height);
        this.targetWorldName = targetWorldName; // اضافه شد
        this.targetRoomId = targetRoomId;
        this.targetSpawnPoint = new Vector2(targetSpawnX, targetSpawnY);
    }
}
