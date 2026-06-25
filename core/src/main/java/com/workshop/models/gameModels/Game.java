package com.workshop.models.gameModels;

import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.models.gameModels.worlds.World;
import com.workshop.services.MapDataService;

import java.util.HashMap;
import java.util.Map;

public class Game {

    // جاذبه‌ی سراسری بازی
    private final static float gravity = 1800.0f;

    // الگوی سینگلتون (فقط یک بازی در کل برنامه وجود دارد)
    private static final Game instance = new Game();

    // دیکشنریِ تمام دنیاهای بازی برای دسترسی سریع
    private final Map<String, World> worlds = new HashMap<>();

    // شوالیه‌ی اصلی بازی (سینگلتون)
    private final HollowKnight hollowKnight = HollowKnight.getInstance();

    // وضعیت فعلی بازی (کجا هستیم؟)
    private World currWorld = null;
    private Room currRoom = null;

    // کانستراکتور خصوصی (الگوی سینگلتون)
    private Game() {
        // به محض اجرای بازی، نقشه‌ها و دنیاها سرهم می‌شوند
        initWorlds();
    }

    public static Game getInstance() {
        return instance;
    }

    // ==========================================
    // کارخانه ساخت دنیاها (Factory Method)
    // ==========================================
    private void initWorlds() {
        // ۱. ساخت و آماده‌سازی دنیای تقاطع‌های فراموش‌شده
        World crossroads = new World("Forgotten Crossroads");

        // (نکته: در آینده می‌توانی آدرس این فایل‌های tmx را از یک فایل جیسون بخوانی)
        Room cross1 = new Room(new MapDataService(new TmxMapLoader().load("maps/crossroads_1.tmx")));
        Room cross2 = new Room(new MapDataService(new TmxMapLoader().load("maps/crossroads_1.tmx")));

        crossroads.addRoom("crossroads_1", cross1);
        crossroads.addRoom("crossroads_2", cross2);

        // ۲. ساخت و آماده‌سازی دنیای مسیر سبز
        World greenPath = new World("Green Path");
        Room green1 = new Room(new MapDataService(new TmxMapLoader().load("maps/crossroads_1.tmx")));

        greenPath.addRoom("greenpath_1", green1);

        // ۳. ثبت دنیاها در دیکشنری مرکزی بازی
        worlds.put(crossroads.getWorldName(), crossroads);
        worlds.put(greenPath.getWorldName(), greenPath);

        // ۴. تنظیم نقطه شروع اولیه‌ی بازی (New Game)
        this.currWorld = crossroads;
        this.currWorld.setStartingRoom("crossroads_1");
        this.currRoom = this.currWorld.getCurrentRoom();
    }

    // ==========================================
    // چرخه‌ی اصلی (Game Loop)
    // ==========================================
    public void update(float delta) {
        // کلاس Game فقط اتاقِ فعلی را آپدیت می‌کند و اتاق هم بقیه اجزا را آپدیت می‌کند
        // شوالیه هم توسط خودِ Room آپدیت می‌شود تا ترتیب فیزیک به هم نریزد
        if (currRoom != null) {
            currRoom.update(delta);
        }
    }

    // ==========================================
    // سیستم انتقال بین دنیاهای مختلف (Cross-World Transition)
    // ==========================================
    public void transitionToDifferentWorld(String targetWorldName, String targetRoomId, Vector2 spawnPoint) {
        World nextWorld = worlds.get(targetWorldName);

        if (nextWorld != null) {
            // ۱. دنیای فعال بازی عوض می‌شود
            this.currWorld = nextWorld;

            // ۲. به دنیای جدید دستور می‌دهیم که شوالیه را در اتاق و مختصات درست قرار دهد
            // (متد transitionToRoom در داخل خودش this.currRoom را هم آپدیت می‌کند)
            this.currWorld.transitionToRoom(targetRoomId, spawnPoint);

            System.out.println("انتقال موفقیت‌آمیز به دنیای: " + targetWorldName + " | اتاق: " + targetRoomId);
        } else {
            System.err.println("خطای بحرانی: دنیایی با نام '" + targetWorldName + "' پیدا نشد!");
        }
    }

    // ==========================================
    // Getter ها و Setter ها
    // ==========================================
    public static float getGravity() {
        return gravity;
    }

    public HollowKnight getHollowKnight() {
        return hollowKnight;
    }

    public World getCurrWorld() {
        return currWorld;
    }

    public Room getCurrRoom() {
        return currRoom;
    }

    public void setCurrWorld(World currWorld) {
        this.currWorld = currWorld;
    }

    public void setCurrRoom(Room currRoom) {
        this.currRoom = currRoom;
    }
}
