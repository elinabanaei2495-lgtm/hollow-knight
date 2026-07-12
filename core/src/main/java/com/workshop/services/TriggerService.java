package com.workshop.services;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.worlds.DoorData;

public class TriggerService {

    public DoorData checkDoorTriggers(HollowKnight knight, Array<DoorData> exitDoors) {


        if (exitDoors == null || exitDoors.isEmpty()) {
            return null;
        }

        for (DoorData door : exitDoors) {
            if (knight.getKnightHitBox().overlaps(door.hitBox)) {
                return door;
            }
        }

        return null;
    }


    public boolean isKnightInsideZone(HollowKnight knight, Rectangle zone) {
        return zone != null && knight.getKnightHitBox().overlaps(zone);
    }
}
