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


    public void transitionToRoom(String targetRoomId, String targetDoorName) {
        Room nextRoom = rooms.get(targetRoomId);

        if (nextRoom != null) {
            this.currentRoom = nextRoom;
            this.currentRoomId = targetRoomId;

            DoorData targetDoor = this.currentRoom.getMapDataService().getDoorByName(targetDoorName);
            HollowKnight knight = Game.getInstance().getHollowKnight();

            if (targetDoor != null && targetDoor.spawnPoint != null) {
                knight.getPosition().set(targetDoor.spawnPoint);
            } else {
                System.err.println("خطا: دری با نام " + targetDoorName + " در اتاق " + targetRoomId + " پیدا نشد!");
            }

            Game.getInstance().setCurrRoom(this.currentRoom);

            this.currentRoom.resetDoorCooldown();
            this.currentRoom.respawnRoomEnemies();
            this.currentRoom.resetBossFightIfUndefeated();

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
