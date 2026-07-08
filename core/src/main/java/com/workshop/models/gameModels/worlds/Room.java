package com.workshop.models.gameModels.worlds;

import com.badlogic.gdx.math.Vector2;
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
    private Vector2 falseKnightSpawnPoint;

    private boolean knightInsideZoteZone = false;

    private final ArrayList<Projectile> activeProjectiles = new ArrayList<>();
    private final List<Enemy> activeEnemies = new ArrayList<>();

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
                   this.falseKnightSpawnPoint = new Vector2(spawnData.position);
                   this.falseKnight = new FalseKnight(new Vector2(falseKnightSpawnPoint));
                   this.falseKnight.setRoom(this);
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

    public void resetBossFightIfUndefeated() {
        if (falseKnightSpawnPoint == null) return;
        if (Game.getInstance().isFalseKnightDefeated()) return;

        this.falseKnight = new FalseKnight(new Vector2(falseKnightSpawnPoint));
        this.falseKnight.setRoom(this);
    }

    private void checkEnvironmentTriggers(HollowKnight knight) {
        if (parentWorld == null) return;

        boolean noclip = Game.getInstance().isNoclip();

        if (!noclip && falseKnight != null &&
            falseKnight.getFalseKnightState() != com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnightState.DEAD) {
            return;
        }

        DoorData hitDoor = triggerService.checkDoorTriggers(knight, mapDataService.getExitDoors());

        if (hitDoor == null) return;

        System.out.println(hitDoor.name);

        if (!noclip && "door_a".equals(hitDoor.name) && !Game.getInstance().hasVisitedZoteZone()) {
            EventManager.getInstance().notify(EventType.SHOW_MESSAGE_POPUP, "You are not ready to defeat False Knight!");
            return;
        }

        if ("final_door".equals(hitDoor.name)) {
            boolean isBossDead = AchievementManager.getInstance().isUnlocked(AchievementType.DEFEAT_FALSE_KNIGHT);

            if (!isBossDead) {
                AchievementManager.getInstance().unlock(AchievementType.COMPLETION);

                if (Game.getInstance().getTotalPlayTime() <= 240f) {
                    AchievementManager.getInstance().unlock(AchievementType.SPEEDRUN);
                }

                System.out.println("VICTORY! You finished the game!");
                Game.getInstance().setGameWon(true);
                return;
            }
        }

        if (hitDoor.targetRoomId != null) {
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

    private void checkZoteMeetingTrigger(HollowKnight knight) {
        if (zote == null) return;

        boolean isInsideNow = triggerService.isKnightInsideZone(knight, mapDataService.getMeetZoteZone());

        if (isInsideNow && !knightInsideZoteZone) {
            Game.getInstance().setHasVisitedZoteZone(true);

            if (!zote.isInConversation()) {
                EventManager.getInstance().notify(EventType.SHOW_MESSAGE_POPUP, "Press E to talk to Zote");
            }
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
        if (Game.getInstance().isNoclip()) {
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
