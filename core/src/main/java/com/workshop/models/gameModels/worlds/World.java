package com.workshop.models.gameModels.worlds;

import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import java.util.HashMap;
import java.util.Map;

public class World {

    private final String worldName;
    private final Map<String, Room> rooms;
    private Room currentRoom;
    private String currentRoomId;

    public World(String worldName) {
        this.worldName = worldName;
        this.rooms = new HashMap<>();
    }

    public void addRoom(String roomId, Room roomObject) {
        rooms.put(roomId, roomObject);
        roomObject.setParentWorld(this);
    }

    public void setStartingRoom(String startingRoomId) {
        this.currentRoom = rooms.get(startingRoomId);
        this.currentRoomId = startingRoomId;
    }

    // متد جابه‌جایی با استفاده از اسم درِ مقصد
    public void transitionToRoom(String targetRoomId, String targetDoorName) {
        Room nextRoom = rooms.get(targetRoomId);

        if (nextRoom != null) {
            this.currentRoom = nextRoom;
            this.currentRoomId = targetRoomId;

            // پیدا کردن درِ مقصد در اتاق جدید و گرفتن مختصات پادریِ آن
            DoorData targetDoor = this.currentRoom.getMapDataService().getDoorByName(targetDoorName);
            HollowKnight knight = Game.getInstance().getHollowKnight();

            if (targetDoor != null && targetDoor.spawnPoint != null) {
                knight.getPosition().set(targetDoor.spawnPoint);
            } else {
                System.err.println("خطا: دری با نام " + targetDoorName + " در اتاق " + targetRoomId + " پیدا نشد!");
            }

            Game.getInstance().setCurrRoom(this.currentRoom);

            // قفل کردن نیم‌ثانیه‌ای درها برای جلوگیری از باگ تله‌پورت پی‌درپی
            this.currentRoom.resetDoorCooldown();
            this.currentRoom.respawnRoomEnemies();

        } else {
            System.err.println("خطا: اتاقی با آیدی " + targetRoomId + " پیدا نشد!");
        }
    }

    public void update(float delta) {
        if (currentRoom != null) {
            currentRoom.update(delta);
        }
    }

    public String getWorldName() { return worldName; }
    public Room getCurrentRoom() { return currentRoom; }
    public String getCurrentRoomId() { return currentRoomId; }
}
