package com.workshop.models.gameModels.worlds;

import com.badlogic.gdx.math.Vector2;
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
import com.workshop.services.MapDataService;
import com.workshop.services.PhysicsService;

import java.util.ArrayList;
import java.util.List;

public class Room {

    private CollisionService collisionService;
    private final PhysicsService physicsService;

    // اینجا فقط سرویس دیتای پردازش شده رو داریم، نه خود TiledMap رو!
    private final MapDataService mapDataService;


    private final ArrayList<Projectile> activeProjectiles = new ArrayList<>();
    private FalseKnight falseKnight;
    private final List<Enemy> enemies = new ArrayList<>();

    public Room(MapDataService mapDataService) {
        this.mapDataService = mapDataService;
        this.physicsService = new PhysicsService();

        // به محض ساخته شدن اتاق، موجودات رو اسپاون می‌کنیم
        spawnEntities();
    }

    private void spawnEntities() {
        HollowKnight knight = Game.getInstance().getHollowKnight();

        for (SpawnPointData spawnData : mapDataService.getSpawnPoints()) {

            // با توجه به اسمی که تو Tiled Map دادی، موجودات رو می‌سازیم
            switch (spawnData.creatureType) {

                case "HollowKnight":
                    // شوالیه از قبل ساخته شده، فقط جاش رو روی مپ تنظیم می‌کنیم
                    knight.getPosition().set(spawnData.position);
                    break;

                case "Crawlid":
                    enemies.add(new Crawlid(spawnData.position));
                    break;

                case "HuskHornhead":
                    enemies.add(new HuskHornhead(spawnData.position));
                    break;

                case "Mossfly":
                    enemies.add(new Mossfly(spawnData.position));
                    break;

                // case "FalseKnight":
                //     this.falseKnight = new FalseKnight(spawnData.position);
                //     break;
            }
        }
    }

    // کانستراکتور فقط دیتای خالص رو به عنوان تزریق وابستگی (Dependency Injection) دریافت می‌کن

    public void update(float delta) {
        HollowKnight knight = Game.getInstance().getHollowKnight();

        if (collisionService == null) {
            collisionService = new CollisionService(knight, this);
        }

        knight.update(delta);
        updateEnemiesLogic(delta, knight);

        if (falseKnight != null){
            falseKnight.update(delta);
        }

        updateProjectiles(delta);
        applyWorldPhysics(delta, knight);
        collisionService.update(delta);
    }

    private void updateEnemiesLogic(float delta, HollowKnight knight) {
        for(Enemy enemy : enemies) {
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

        for (Enemy enemy : enemies) {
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
    public List<Enemy> getEnemies() { return enemies; }
    public FalseKnight getFalseKnight() { return falseKnight; }
    public CollisionService getCollisionService() { return collisionService; }
    public ArrayList<Projectile> getActiveProjectiles() { return activeProjectiles; }
    public MapDataService getMapDataService() { return mapDataService; }
}
