package com.workshop.models.gameModels.worlds;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;

import java.util.HashMap;
import java.util.Map;

public class World {

    // نام این دنیا (مثلاً "Forgotten Crossroads" یا "Green Path")
    private final String worldName;

    // دیکشنریِ اتاق‌های زیرمجموعه‌ی این دنیا
    private final Map<String, Room> rooms;

    // اتاقی که شوالیه در حال حاضر در این دنیا داخل آن است
    private Room currentRoom;

    public World(String worldName) {
        this.worldName = worldName;
        this.rooms = new HashMap<>();
    }

    // متد اضافه کردن یک اتاق جدید به این دنیا در زمان راه‌اندازی (Init)
    public void addRoom(String roomId, Room roomObject) {
        rooms.put(roomId, roomObject);
        roomObject.setParentWorld(this); // به اتاق می‌گوییم مدیرش کیست تا بتونه باهاش ارتباط بگیره
    }

    // تنظیم اتاق اولیه برای زمانی که تازه وارد این دنیا می‌شویم
    public void setStartingRoom(String startingRoomId) {
        this.currentRoom = rooms.get(startingRoomId);
    }

    // قلب تپنده‌ی جابه‌جایی: انتقال شوالیه از یک در به اتاق دیگر
    public void transitionToRoom(String targetRoomId, Vector2 targetSpawnPoint) {
        Room nextRoom = rooms.get(targetRoomId);

        if (nextRoom != null) {
            // ۱. تغییر اتاق فعال در این دنیا (اتاق قبلی خودکار فریز می‌شود)
            this.currentRoom = nextRoom;

            // ۲. انتقال فیزیکی شوالیه به مختصات ورود در اتاق جدید
            HollowKnight knight = Game.getInstance().getHollowKnight();
            knight.getPosition().set(targetSpawnPoint);

            // ۳. خبر دادن به کلاس مرکزی Game که اتاقِ اصلیِ بازی عوض شده است
            // (این خط بسیار مهم است تا متد آپدیتِ کلاس Game بداند حالا باید کدام اتاق را پردازش کند)
            Game.getInstance().setCurrRoom(this.currentRoom);
            this.currentRoom.getGraveyardService().respawnAll(currentRoom.getActiveEnemies());

            // ۴. در آینده اگر سیستم رسپاون دشمنان (مثل EnemyManager) را برای
            // بازگشت به اتاق‌های قبلی ساختی، متد زنده کردن جنازه‌ها را اینجا صدا بزن:
            // this.currentRoom.getEnemyManager().respawnAllCorpses();

        } else {
            System.err.println("خطا: اتاقی با آیدی '" + targetRoomId + "' در دنیای '" + worldName + "' پیدا نشد!");
        }
    }

    // آپدیت کردن فیزیک و منطقِ اتاقی که الان در آن هستیم
    public void update(float delta) {
        // فریم‌ریت بازی افت نمی‌کند چون فقط یک اتاق (اتاق فعلی) آپدیت می‌شود
        if (currentRoom != null) {
            currentRoom.update(delta);
        }
    }

    // --- Getters ---
    public String getWorldName() {
        return worldName;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }
}
