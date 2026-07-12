package com.workshop.services;

import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.entities.livings.enemies.generalEnemies.GuardianCrystal;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnightState;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import com.workshop.models.gameModels.entities.projectiles.HowlingWraiths;
import com.workshop.models.gameModels.entities.projectiles.Projectile;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.models.gameModels.worlds.SolidBlock;

import java.util.ArrayList;
import java.util.List;

public class CollisionService {

    private static final int LASER_DAMAGE = 1;
    private static final float LASER_UPWARD_LAUNCH_SPEED = 550f;
    private static final float NAIL_RANGE_ON_ENEMIES = 60f;
    private static final float NAIL_RANGE_ON_BOSS = 80f;
    private static final float BOSS_SEPARATION_GAP = 4f;

    private final HollowKnight knight;
    private final Room room;


    private boolean attackRegisteredOnBoss = false;
    private boolean attackRegisteredOnEnemies = false;
    private boolean wasAttackingLastFrame = false;

    public CollisionService(HollowKnight knight, Room room) {
        this.knight = knight;
        this.room = room;
    }

    public void update(float delta) {
        FalseKnight boss = room.getFalseKnight();

        boolean noclip = Game.getInstance().isNoclip();

        boolean isAttackingNow = knight.isAttacking();
        if (!isAttackingNow && wasAttackingLastFrame) {
            attackRegisteredOnBoss = false;
            attackRegisteredOnEnemies = false;
        }
        wasAttackingLastFrame = isAttackingNow;

        if (!noclip) {
            checkEnemiesTouchingKnight();
        }
        checkKnightAttackOnEnemies();
        checkPogoOnSpikes();

        if (boss != null) {
            if (!noclip) {
                checkBossTouchingKnight(boss);
            }
            checkKnightAttackOnBoss(boss);
        }

        ArrayList<Projectile> projectiles = room.getActiveProjectiles();
        if (projectiles != null && !projectiles.isEmpty()) {
            checkProjectiles(projectiles, room.getActiveEnemies(), boss, noclip);
        }
    }

    private void checkEnemiesTouchingKnight() {
        for (Enemy enemy : room.getActiveEnemies()) {
            if (isDeadOrDying(enemy)) continue;

            if (enemy instanceof GuardianCrystal) {
                applyGuardianLaserIfHitsKnight((GuardianCrystal) enemy);
            }

            if (knight.getKnightHitBox().overlaps(enemy.getEnemyHitBox())) {
                enemy.collideWithKnight(knight.getPosition());

                if (knight.isPogoSlashing()) continue;

                float enemyCenterX = getCenterX(enemy.getEnemyHitBox());
                knight.takeDamage(enemy.getAmountOfDamage(), enemyCenterX);
                break;
            }
        }
    }

    private void applyGuardianLaserIfHitsKnight(GuardianCrystal guardian) {
        if (!guardian.isFiring()) return;
        if (!guardian.getLaserHitBox().overlaps(knight.getKnightHitBox())) return;

        int hpBeforeHit = knight.getHp();
        float laserSourceCenterX = getCenterX(guardian.getEnemyHitBox());

        knight.takeDamage(LASER_DAMAGE, laserSourceCenterX);

        boolean damageWasApplied = knight.getHp() < hpBeforeHit;
        if (damageWasApplied && knight.getActionState() != ActionState.DEAD) {
            knight.getVelocity().y = LASER_UPWARD_LAUNCH_SPEED;
        }
    }

    private void checkKnightAttackOnEnemies() {
        if (!knight.isAttacking()) return;
        if (knight.isPogoSlashing()) return;
        if (attackRegisteredOnEnemies) return;

        Rectangle nailHitbox = knight.buildNailHitbox(NAIL_RANGE_ON_ENEMIES);

        for (Enemy enemy : room.getActiveEnemies()) {
            if (enemy.getState() == EnemyState.HIT || isDeadOrDying(enemy)) continue;

            if (nailHitbox.overlaps(enemy.getEnemyHitBox())) {
                applyNailHitReaction();
                enemy.takeDamage(knight.getNailDamage());
                knight.addSoul(knight.getSoulGain());
                attackRegisteredOnEnemies = true;
            }
        }
    }

    private void checkBossTouchingKnight(FalseKnight boss) {
        if (boss.getFalseKnightState() == FalseKnightState.DEAD) return;
        if (knight.isPogoSlashing()) return;

        float bossCenterX = getCenterX(boss.getBodyHitBox());
        boolean bodyOverlap = knight.getKnightHitBox().overlaps(boss.getBodyHitBox());

        if (knight.getKnightHitBox().overlaps(boss.getMaceHitBox())) {
            knight.takeDamage(2, bossCenterX);
        } else if (bodyOverlap) {
            knight.takeDamage(1, bossCenterX);
        }

        if (bodyOverlap) {
            pushKnightOutOfBoss(boss);
        }
    }

    private void pushKnightOutOfBoss(FalseKnight boss) {
        Rectangle knightBox = knight.getKnightHitBox();
        Rectangle bossBox = boss.getBodyHitBox();

        float leftSideX = bossBox.x - knightBox.width - BOSS_SEPARATION_GAP;
        float rightSideX = bossBox.x + bossBox.width + BOSS_SEPARATION_GAP;

        boolean preferLeft = getCenterX(knightBox) < getCenterX(bossBox);
        float targetX = preferLeft ? leftSideX : rightSideX;

        if (isBlockedBySolid(targetX)) {
            float otherSideX = preferLeft ? rightSideX : leftSideX;
            if (!isBlockedBySolid(otherSideX)) {
                targetX = otherSideX;
            }
        }

        knight.getPosition().x = targetX;

        boolean pushedLeft = targetX <= leftSideX;
        if (pushedLeft && knight.getVelocity().x > 0) knight.getVelocity().x = 0;
        if (!pushedLeft && knight.getVelocity().x < 0) knight.getVelocity().x = 0;

        knightBox.setPosition(knight.getPosition().x, knight.getPosition().y);
    }

    private boolean isBlockedBySolid(float candidateX) {
        Rectangle knightBox = knight.getKnightHitBox();
        Rectangle candidate = new Rectangle(candidateX, knightBox.y + 2f, knightBox.width, knightBox.height - 4f);

        for (SolidBlock block : room.getMapDataService().getSolidBlocks()) {
            if (candidate.overlaps(block.getBounds())) return true;
        }
        return false;
    }

    private void checkKnightAttackOnBoss(FalseKnight boss) {
        if (!knight.isAttacking()) return;
        if (boss.getFalseKnightState() == FalseKnightState.DEAD) return;
        if (attackRegisteredOnBoss) return;

        Rectangle nailHitbox = knight.buildNailHitbox(NAIL_RANGE_ON_BOSS);

        if (nailHitbox.overlaps(boss.getBodyHitBox())) {
            applyNailHitReaction();
            boss.takeDamage(knight.getNailDamage());
            knight.addSoul(knight.getSoulGain());
            attackRegisteredOnBoss = true;
        }
    }

    private void checkProjectiles(ArrayList<Projectile> projectiles, List<Enemy> enemies, FalseKnight boss, boolean noclip) {
        for (Projectile projectile : projectiles) {
            if (!projectile.isActive()) continue;

            if (projectile.isFriendly()) {
                hitEnemiesWithProjectile(projectile, enemies);
                hitBossWithProjectile(projectile, boss);
            } else if (!noclip) {
                hitKnightWithProjectile(projectile);
            }
        }
    }

    private void hitEnemiesWithProjectile(Projectile projectile, List<Enemy> enemies) {
        if (enemies == null) return;

        for (Enemy enemy : enemies) {
            if (isDeadOrDying(enemy)) continue;
            if (!projectile.getHitbox().overlaps(enemy.getEnemyHitBox())) continue;

            if (projectile instanceof HowlingWraiths) {
                if (((HowlingWraiths) projectile).isPulseActive()) {
                    enemy.takeDamage(projectile.getDamage());
                }
                continue;
            }

            if (projectile.hasAlreadyHit(enemy)) continue;

            projectile.registerHit(enemy);
            enemy.takeDamage(projectile.getDamage());

            if (!projectile.isPiercing()) {
                projectile.deactivate();
                break;
            }
        }
    }

    private void hitBossWithProjectile(Projectile projectile, FalseKnight boss) {
        if (boss == null || boss.getFalseKnightState() == FalseKnightState.DEAD) return;
        if (!projectile.isActive()) return;
        if (!projectile.getHitbox().overlaps(boss.getBodyHitBox())) return;

        if (projectile instanceof HowlingWraiths) {
            if (((HowlingWraiths) projectile).isPulseActive()) {
                boss.takeDamage(projectile.getDamage());
            }
            return;
        }

        if (projectile.hasAlreadyHit(boss)) return;

        projectile.registerHit(boss);
        boss.takeDamage(projectile.getDamage());
        if (!projectile.isPiercing()) projectile.deactivate();
    }

    private void hitKnightWithProjectile(Projectile projectile) {
        if (!projectile.getHitbox().overlaps(knight.getKnightHitBox())) return;

        float projectileCenterX = getCenterX(projectile.getHitbox());
        knight.takeDamage(projectile.getDamage(), projectileCenterX);
        projectile.deactivate();
    }

    private void applyNailHitReaction() {
        if (knight.isPogoSlashing()) {
            knight.pogoBounce();
        } else if (knight.getActionState() == ActionState.ATTACK) {
            knight.applyAttackRecoil();
        }
    }

    private void checkPogoOnSpikes() {
        if (!knight.isPogoSlashing()) return;

        Rectangle nailHitbox = knight.buildNailHitbox(NAIL_RANGE_ON_ENEMIES);

        for (SolidBlock block : room.getMapDataService().getSolidBlocks()) {
            if (block.isDeadly() && nailHitbox.overlaps(block.getBounds())) {
                knight.pogoBounce();
                break;
            }
        }
    }

    private boolean isDeadOrDying(Enemy enemy) {
        return enemy.getState() == EnemyState.DEAD || enemy.getState() == EnemyState.DYING;
    }

    private float getCenterX(Rectangle hitBox) {
        return hitBox.x + hitBox.width / 2f;
    }
}
