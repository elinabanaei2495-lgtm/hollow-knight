package com.workshop.services;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.worlds.DoorData;

public class TriggerService {

    /**
     * این متد لیست درها را بررسی می‌کند و اگر شوالیه با هر کدام برخورد داشت،
     * دیتای همان در را برمی‌گرداند. در غیر این صورت null می‌دهد.
     */
    public DoorData checkDoorTriggers(HollowKnight knight, Array<DoorData> exitDoors) {

        // اگر هنوز دری لود نشده بود، کاری نکن
        if (exitDoors == null || exitDoors.isEmpty()) {
            return null;
        }

        for (DoorData door : exitDoors) {
            // آیا هیت‌باکس شوالیه روی مستطیل در افتاده است؟
            if (knight.getKnightHitBox().overlaps(door.hitBox)) {
                return door; // به محض اولین برخورد، مشخصات در را پس بده
            }
        }

        return null; // هیچ دربی لمس نشده است
    }

    /** بررسی اینکه شوالیه داخل یک ناحیه مشخص (مثل ناحیه ملاقات زوت) هست یا نه */
    public boolean isKnightInsideZone(HollowKnight knight, Rectangle zone) {
        return zone != null && knight.getKnightHitBox().overlaps(zone);
    }
}
