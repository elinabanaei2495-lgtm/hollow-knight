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

    private CollisionService collisionService;
    private final PhysicsService physicsService;
    private final TriggerService triggerService;
    private final GraveyardService graveyardService;
    private final MapDataService mapDataService;

    private World parentWorld;
    private FalseKnight falseKnight;

    private final ArrayList<Projectile> activeProjectiles = new ArrayList<>();
    private final List<Enemy> activeEnemies = new ArrayList<>();

    // متغیر جلوگیری از ورود مجدد ناخواسته به در
    private float doorCooldown = 0f;

    public Room(MapDataService mapDataService) {
        this.mapDataService = mapDataService;
        this.physicsService = new PhysicsService();
        this.triggerService = new TriggerService();
        this.graveyardService = new GraveyardService();

        spawnEntities();
    }

    public void setParentWorld(World parentWorld) {
        this.parentWorld = parentWorld;
    }

    private void spawnEntities() {
        // شوالیه دیگر اینجا اسپاون نمی‌شود. فقط دشمنان!
        for (SpawnPointData spawnData : mapDataService.getSpawnPoints()) {
            switch (spawnData.creatureType) {
                case "Crawlid":
                    activeEnemies.add(new Crawlid(spawnData.position));
                    break;
                case "HuskHornhead":
                    activeEnemies.add(new HuskHornhead(spawnData.position));
                    break;
                case "Mossfly":
                    activeEnemies.add(new Mossfly(spawnData.position));
                    break;
               case "FalseKnight":
                   this.falseKnight = new FalseKnight(spawnData.position);
                break;
            }
        }
    }

    public void resetDoorCooldown() {
        this.doorCooldown = 0.5f;
    }

    public void update(float delta) {
        HollowKnight knight = Game.getInstance().getHollowKnight();

        if (collisionService == null) {
            collisionService = new CollisionService(knight, this);
        }

        knight.update(delta);
        updateEnemiesLogic(delta, knight);

        // 🌟 تغییر کلیدی اینجاست: چشم‌های باس رو باز می‌کنیم!
        if (falseKnight != null){
            // اول مختصات لحظه‌ای شوالیه رو به باس می‌دیم
            falseKnight.updateKnightPosition(knight.getPosition());
            // بعد به باس می‌گیم خودش رو آپدیت کنه
            falseKnight.update(delta);
        }

        updateProjectiles(delta);

        applyWorldPhysics(delta, knight);
        collisionService.update(delta);
        graveyardService.collectCorpses(this.activeEnemies);

        // مدیریت تایمر درها برای جلوگیری از افتادن در لوپ
        if (doorCooldown > 0) {
            doorCooldown -= delta;
        } else {
            checkEnvironmentTriggers(knight);
        }
    }

    public void respawnRoomEnemies() {
        graveyardService.respawnAll(this.activeEnemies);
    }

    private void checkEnvironmentTriggers(HollowKnight knight) {
        if (parentWorld == null) return;

        // 🌟 سیستم قفل باس‌فایت (Arena Lock):
        // اگر این اتاق باس دارد و باس هنوز نمرده است، هیچ دری کار نمی‌کند و شوالیه در اتاق حبس می‌شود!
        if (falseKnight != null && falseKnight.getFalseKnightState() != com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnightState.DEAD) {
            return; // خروج از متد (درها نادیده گرفته می‌شوند)
        }

        DoorData hitDoor = triggerService.checkDoorTriggers(knight, mapDataService.getExitDoors());

        if (hitDoor != null) {
            // پاس دادن targetDoorName برای تعیین دقیق نقطه‌ی فرود
            if (hitDoor.targetWorldName != null && !hitDoor.targetWorldName.equals(parentWorld.getWorldName())) {
                Game.getInstance().transitionToDifferentWorld(
                    hitDoor.targetWorldName,
                    hitDoor.targetRoomId,
                    hitDoor.targetDoorName
                );
            } else {
                parentWorld.transitionToRoom(hitDoor.targetRoomId, hitDoor.targetDoorName);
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
            knight.getPosition(), knight.getVelocity(), knight.getKnightHitBox(),
            knight, mapDataService.getSolidBlocks(), delta, applyKnightGravity
        );

        for (Enemy enemy : activeEnemies) {
            boolean applyEnemyGravity = !(enemy instanceof FlyingEnemy);
            physicsService.applyPhysics(
                enemy.getPosition(), enemy.getVelocity(), enemy.getEnemyHitBox(),
                enemy, mapDataService.getSolidBlocks(), delta, applyEnemyGravity
            );
        }

        if (falseKnight != null) {
            physicsService.applyPhysics(
                falseKnight.getPosition(), falseKnight.getVelocity(), falseKnight.getBodyHitBox(),
                falseKnight, mapDataService.getSolidBlocks(), delta, true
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

    public List<Enemy> getActiveEnemies() { return activeEnemies; }
    public FalseKnight getFalseKnight() { return falseKnight; }
    public CollisionService getCollisionService() { return collisionService; }
    public GraveyardService getGraveyardService() { return graveyardService; }
    public ArrayList<Projectile> getActiveProjectiles() { return activeProjectiles; }
    public MapDataService getMapDataService() { return mapDataService; }
}
