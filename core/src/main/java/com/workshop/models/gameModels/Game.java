package com.workshop.models.gameModels;

import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.worlds.ForgottenCrossroads;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.models.gameModels.worlds.World;

import java.util.List;

public class Game {
    private final static float gravity = 1800.0f;
    private static Game instance = new Game();
    private final List<World> worlds = List.of(new ForgottenCrossroads());

    private final HollowKnight hollowKnight = HollowKnight.getInstance();

    private World currWorld = null;
    private Room currRoom = null;

    private Game() {}

    public static float getGravity() { return gravity; }
    public HollowKnight getHollowKnight() { return hollowKnight; }
    public World getCurrWorld() { return currWorld; }
    public void setCurrWorld(World currWorld) { this.currWorld = currWorld; }
    public void setCurrRoom(Room currRoom) { this.currRoom = currRoom; }
    public Room getCurrRoom() { return currRoom; }

    public static Game getInstance() {
        return instance;
    }

    public void update(float delta) {
        // نکته مهم: اگر توی Room کلاس HollowKnight رو آپدیت می‌کنی،
        // دیگه اینجا صداش نزن تا دو بار تو یک فریم آپدیت نشه!
        // hollowKnight.update(delta);

        if (currRoom != null) {
            currRoom.update(delta);
        }
    }
}
