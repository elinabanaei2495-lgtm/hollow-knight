package com.workshop.models.gameModels.worlds;

import com.workshop.models.enums.AchievementType;
import com.workshop.models.enums.EventType;
import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enemies.forgottenCrossroadEnemies.Crawlid;
import com.workshop.models.gameModels.entities.livings.enemies.generalEnemies.GuardianCrystal;
import com.workshop.models.gameModels.entities.livings.enemies.generalEnemies.HuskHornhead;
import com.workshop.models.gameModels.entities.livings.enemies.greenPathEnemies.Mossfly;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnightState;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.livings.zote.Zote;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import com.workshop.models.gameModels.entities.projectiles.Projectile;
import com.workshop.services.CollisionService;
import com.workshop.services.GraveyardService;
import com.workshop.services.MapDataService;
import com.workshop.services.PhysicsService;
import com.workshop.services.TriggerService;
import com.workshop.services.eventManagers.AchievementManager;
import com.workshop.services.eventManagers.EventManager;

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
    private Zote zote;

    // آیا شوالیه همین الان داخل ناحیه ملاقات زوت است؟ (برای اعلان فقط در لحظه ورود)
    private boolean knightInsideZoteZone = false;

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
                case "Crystallized":
                    activeEnemies.add(new GuardianCrystal(spawnData.position));
                    break;
                case "Zote":
                    this.zote = new Zote(spawnData.position);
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

        if (falseKnight != null) {
            // 🌟 ماشه دستاورد باس فایت 🌟
            if (falseKnight.getFalseKnightState() == FalseKnightState.DEAD) {
                AchievementManager.getInstance().unlock(AchievementType.DEFEAT_FALSE_KNIGHT);
                Game.getInstance().setFalseKnightDefeated(true);
            }

            falseKnight.updateKnightPosition(knight.getPosition());
            falseKnight.update(delta);
        }

        updateProjectiles(delta);

        applyWorldPhysics(delta, knight);
        collisionService.update(delta);

        graveyardService.collectCorpses(this.activeEnemies);

        if (doorCooldown > 0) {
            doorCooldown -= delta;
        } else {
            checkEnvironmentTriggers(knight);
        }

        checkZoteMeetingTrigger(knight);
    }

    public void respawnRoomEnemies() {
        graveyardService.respawnAll(this.activeEnemies);
    }

    private void checkEnvironmentTriggers(HollowKnight knight) {
        if (parentWorld == null) return;

        // چیت نوکلیپ: شرط‌های ورود و خروج درها نادیده گرفته می‌شوند
        boolean ignoreDoorConditions = Game.getInstance().isNoclip();

        // قفل بودن درها موقع زنده بودن باس
        if (!ignoreDoorConditions && falseKnight != null && falseKnight.getFalseKnightState() != com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnightState.DEAD) {
            return;
        }

        DoorData hitDoor = triggerService.checkDoorTriggers(knight, mapDataService.getExitDoors());

        if (hitDoor != null) {

            // 🌟 بررسی رسیدن به محل پایان بازی (مثلاً دری به اسم final_door)
            if (hitDoor.targetDoorName.equals("final_door") /* یا هر اسمی که تو Tiled دادی */) {

                // چک می‌کنیم آیا باس رو کشته؟ (استفاده از سیستم دستاورد به عنوان منبع حقیقت)
                boolean isBossDead = AchievementManager.getInstance().isUnlocked(com.workshop.models.enums.AchievementType.DEFEAT_FALSE_KNIGHT);

                if (isBossDead) {
                    // ۱. باز کردن دستاورد پایان بازی
                    AchievementManager.getInstance().unlock(com.workshop.models.enums.AchievementType.COMPLETION);

                    // ۲. چک کردن زمان برای دستاورد اسپیدران (از مدل Game می‌گیریم)
                    if (Game.getInstance().getTotalPlayTime() <= 240f) {
                       AchievementManager.getInstance().unlock(com.workshop.models.enums.AchievementType.SPEEDRUN);
                    }

                    System.out.println("VICTORY! You finished the game!");
                    // اینجا می‌تونی دستور لود کردن منوی تیتراژ پایان (Credits) رو بدی
                    return;
                }
            }

            // انتقال عادی بین اتاق‌ها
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
    /** نمایش پیام راهنمای گفتگو با زوت، فقط در لحظه ورود شوالیه به ناحیه meetZote */
    private void checkZoteMeetingTrigger(HollowKnight knight) {
        if (zote == null) return;

        boolean isInsideNow = triggerService.isKnightInsideZone(knight, mapDataService.getMeetZoteZone());

        if (isInsideNow && !knightInsideZoteZone && !zote.isInConversation()) {
            EventManager.getInstance().notify(EventType.SHOW_MESSAGE_POPUP, "Press E to talk to Zote");
        }

        knightInsideZoteZone = isInsideNow;
    }

    private void updateEnemiesLogic(float delta, HollowKnight knight) {
        for(Enemy enemy : activeEnemies) {
            if (enemy instanceof Mossfly) {
                ((Mossfly) enemy).updateKnightPosition(knight.getPosition());
            }
            else if (enemy instanceof HuskHornhead) {
                ((HuskHornhead) enemy).setKnightPosition(knight.getPosition());
            }
            else if (enemy instanceof GuardianCrystal) {
                ((GuardianCrystal) enemy).updateKnightPosition(knight.getPosition());
            }
            enemy.update(delta);
        }
    }

    private void applyWorldPhysics(float delta, HollowKnight knight) {
        // 🌟 تغییر کلیدی: اگر در حال CAST_SPELL است، جاذبه روی او اعمال نشود!
        if (Game.getInstance().isNoclip()) {
            // چیت نوکلیپ: نه جاذبه و نه برخورد با موانع روی شوالیه اثر دارد
            physicsService.applyNoclipMovement(
                knight.getPosition(), knight.getVelocity(), knight.getKnightHitBox(),
                knight, delta
            );
        } else {
            boolean applyKnightGravity = (knight.getActionState() != ActionState.DASH &&
                knight.getActionState() != ActionState.CAST_SPELL);

            physicsService.applyPhysics(
                knight.getPosition(), knight.getVelocity(), knight.getKnightHitBox(),
                knight, mapDataService.getSolidBlocks(), delta, applyKnightGravity
            );
        }

        for (Enemy enemy : activeEnemies) {
            // دشمن پرنده فقط تا وقتی زنده است از جاذبه معاف است؛ جسدش باید روی زمین بیفتد
            boolean applyEnemyGravity = true;
            if (enemy instanceof Mossfly) {
                applyEnemyGravity = ((Mossfly) enemy).isAffectedByGravity();
            }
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
            physicsService.checkProjectileWallCollision(proj, mapDataService.getSolidBlocks());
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

    public void removeBoss() {
        this.falseKnight = null;
    }

    public Zote getZote() { return zote; }
    public boolean isKnightAtZoteMeetingZone() { return knightInsideZoteZone; }
    public List<Enemy> getActiveEnemies() { return activeEnemies; }
    public FalseKnight getFalseKnight() { return falseKnight; }
    public CollisionService getCollisionService() { return collisionService; }
    public GraveyardService getGraveyardService() { return graveyardService; }
    public ArrayList<Projectile> getActiveProjectiles() { return activeProjectiles; }
    public MapDataService getMapDataService() { return mapDataService; }
}
