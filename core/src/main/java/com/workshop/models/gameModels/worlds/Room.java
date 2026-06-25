package com.workshop.models.gameModels.worlds;

import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enemies.FlyingEnemy;
import com.workshop.models.gameModels.entities.livings.enemies.forgottenCrossroadEnemies.Crawlid;
import com.workshop.models.gameModels.entities.livings.enemies.generalEnemies.HuskHornhead;
import com.workshop.models.gameModels.entities.livings.enemies.greenPathEnemies.Mossfly;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import com.workshop.models.gameModels.entities.projectiles.Projectile;
import com.workshop.services.CollisionService;
import com.workshop.services.GraveyardService;
import com.workshop.services.MapDataService;
import com.workshop.services.PhysicsService;
import com.workshop.services.TriggerService;

import java.util.ArrayList;
import java.util.List;

public class Room {

    // --- سرویس‌ها ---
    private CollisionService collisionService; // مقداردهی تنبل (Lazy) برای جلوگیری از کرش جاوا
    private final PhysicsService physicsService;
    private final TriggerService triggerService;
    private final GraveyardService graveyardService;
    private final MapDataService mapDataService;

    // --- متغیرهای منطقی ---
    private World parentWorld;
    private FalseKnight falseKnight;

    // روم، مالکِ اصلی تمام موجودات زنده و پرتابه‌های داخل خودش است
    private final ArrayList<Projectile> activeProjectiles = new ArrayList<>();
    private final List<Enemy> activeEnemies = new ArrayList<>();

    public Room(MapDataService mapDataService) {
        this.mapDataService = mapDataService;

        // مقداردهی سرویس‌های مستقل در زمان تولد روم
        this.physicsService = new PhysicsService();
        this.triggerService = new TriggerService();
        this.graveyardService = new GraveyardService();

        spawnEntities();
    }

    public void setParentWorld(World parentWorld) {
        this.parentWorld = parentWorld;
    }

    private void spawnEntities() {
        HollowKnight knight = Game.getInstance().getHollowKnight();

        for (SpawnPointData spawnData : mapDataService.getSpawnPoints()) {
            switch (spawnData.creatureType) {
                case "HollowKnight":
                    knight.getPosition().set(spawnData.position);
                    break;
                case "Crawlid":
                    activeEnemies.add(new Crawlid(spawnData.position));
                    break;
                case "HuskHornhead":
                    activeEnemies.add(new HuskHornhead(spawnData.position));
                    break;
                case "Mossfly":
                    activeEnemies.add(new Mossfly(spawnData.position));
                    break;
                // case "FalseKnight":
                //     this.falseKnight = new FalseKnight(spawnData.position);
                //     break;
            }
        }
    }

    public void update(float delta) {
        HollowKnight knight = Game.getInstance().getHollowKnight();

        // مقداردهی در اولین فریم برای دسترسی امن به نمونه شوالیه
        if (collisionService == null) {
            collisionService = new CollisionService(knight, this);
        }

        // ۱. آپدیت منطق و انیمیشن شوالیه و دشمنان
        knight.update(delta);
        updateEnemiesLogic(delta, knight);

        if (falseKnight != null){
            falseKnight.update(delta);
        }
        updateProjectiles(delta);

        // ۲. اعمال برخوردهای سخت و جاذبه (دیوارها و سقف)
        applyWorldPhysics(delta, knight);

        // ۳. بررسی برخوردهای نرمِ مبارزاتی (شمشیر، آسیب و سپر)
        collisionService.update(delta);

        // ۴. جمع‌آوری جنازه‌ها توسط سرویس قبرستان
        graveyardService.collectCorpses(this.activeEnemies);

        // ۵. بررسی تریگرهای محیطی (مثل رفتن به اتاق یا دنیای بعدی)
        checkEnvironmentTriggers(knight);
    }

    // متدی که کلاس World هنگام ورود مجدد شوالیه به این اتاق صدا می‌زند
    public void respawnRoomEnemies() {
        graveyardService.respawnAll(this.activeEnemies);
    }

    private void checkEnvironmentTriggers(HollowKnight knight) {
        if (parentWorld == null) return;

        DoorData hitDoor = triggerService.checkDoorTriggers(knight, mapDataService.getExitDoors());

        if (hitDoor != null) {
            // بررسی می‌کنیم که آیا این در ما را به یک دنیای کاملاً جدید می‌برد؟
            if (hitDoor.targetWorldName != null && !hitDoor.targetWorldName.equals(parentWorld.getWorldName())) {
                Game.getInstance().transitionToDifferentWorld(
                    hitDoor.targetWorldName,
                    hitDoor.targetRoomId,
                    hitDoor.targetSpawnPoint
                );
            } else {
                // جابه‌جایی درون همین دنیای فعلی
                parentWorld.transitionToRoom(hitDoor.targetRoomId, hitDoor.targetSpawnPoint);
            }
        }
    }

    private void updateEnemiesLogic(float delta, HollowKnight knight) {
        for(Enemy enemy : activeEnemies) {
            if (enemy instanceof FlyingEnemy) {
                ((FlyingEnemy) enemy).updateKnightPosition(knight.getPosition());
            }
            else if (enemy instanceof HuskHornhead) {
                ((HuskHornhead) enemy).setKnightPosition(knight.getPosition());
            }
            enemy.update(delta);
        }
    }

    private void applyWorldPhysics(float delta, HollowKnight knight) {
        boolean applyKnightGravity = (knight.getActionState() != ActionState.DASH);
        physicsService.applyPhysics(
            knight.getPosition(),
            knight.getVelocity(),
            knight.getKnightHitBox(),
            knight,
            mapDataService.getSolidBlocks(),
            delta,
            applyKnightGravity
        );

        for (Enemy enemy : activeEnemies) {
            boolean applyEnemyGravity = !(enemy instanceof FlyingEnemy);
            physicsService.applyPhysics(
                enemy.getPosition(),
                enemy.getVelocity(),
                enemy.getEnemyHitBox(),
                enemy,
                mapDataService.getSolidBlocks(),
                delta,
                applyEnemyGravity
            );
        }

        if (falseKnight != null) {
            physicsService.applyPhysics(
                falseKnight.getPosition(),
                falseKnight.getVelocity(),
                falseKnight.getBodyHitBox(),
                falseKnight,
                mapDataService.getSolidBlocks(),
                delta,
                true
            );
        }
    }

    private void updateProjectiles(float delta) {
        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            Projectile proj = activeProjectiles.get(i);
            proj.update(delta);
            if (!proj.isActive()) {
                activeProjectiles.remove(i);
            }
        }
    }

    public void spawnProjectile(Projectile projectile) {
        if (projectile != null) {
            this.activeProjectiles.add(projectile);
        }
    }

    // --- Getters ---
    public List<Enemy> getActiveEnemies() { return activeEnemies; }
    public FalseKnight getFalseKnight() { return falseKnight; }
    public CollisionService getCollisionService() { return collisionService; }
    public GraveyardService getGraveyardService() { return graveyardService; }
    public ArrayList<Projectile> getActiveProjectiles() { return activeProjectiles; }
    public MapDataService getMapDataService() { return mapDataService; }
}
