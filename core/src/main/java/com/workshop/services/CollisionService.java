package com.workshop.services;

import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnightState;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.projectiles.Projectile;
import com.workshop.models.gameModels.worlds.Room;

import java.util.ArrayList;
import java.util.List;

public class CollisionService {

    private final HollowKnight knight;
    private final Room room;

    public CollisionService(HollowKnight knight, Room room) {
        this.knight = knight;
        this.room = room;
    }

    public void update(float delta) {
        FalseKnight falseKnight= room.getFalseKnight();
        checkKnightWithEnemies();
        checkKnightAttackWithEnemies();
        ArrayList<Projectile> activeProjectiles= room.getActiveProjectiles();

        if (falseKnight != null) {
            checkKnightWithBoss(falseKnight);
            checkKnightAttackWithBoss(falseKnight);
        }
        if (activeProjectiles != null && !activeProjectiles.isEmpty()) {
            checkProjectiles(activeProjectiles,room.getActiveEnemies(),falseKnight);
        }
    }

    private void checkKnightWithEnemies() {
        List<Enemy> enemies = room.getActiveEnemies();
        for (Enemy enemy : enemies) {
            if (knight.getKnightHitBox().overlaps(enemy.getEnemyHitBox())) {
                enemy.collideWithKnight(knight.getPosition());
                knight.takeDamage(enemy.getAmountOfDamage());
                break;
            }
        }
    }

    private void checkKnightAttackWithEnemies() {
        if (knight.getActionState() != com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState.ATTACK) {
            return;
        }

        List<Enemy> enemies = room.getActiveEnemies();
        Rectangle attackHitbox = new Rectangle();
        float attackRange = 60f;

        if (knight.getDirection() == Direction.RIGHT) {
            attackHitbox.set(knight.getPosition().x + 30, knight.getPosition().y, attackRange, 40);
        } else {
            attackHitbox.set(knight.getPosition().x - attackRange, knight.getPosition().y, attackRange, 40);
        }

        for (Enemy enemy : enemies) {
            if (enemy.getState() == EnemyState.HIT ||
                enemy.getState() == EnemyState.DEAD) {
                continue;
            }
            if (attackHitbox.overlaps(enemy.getEnemyHitBox())) {
                knight.applyAttackRecoil();
                enemy.takeDamage(1);

                // 🌟 ۱۱ واحد سول در صورت حمله موفق به ماب معمولی
                knight.addSoul(11);
            }
        }
    }

    private void checkKnightWithBoss(FalseKnight boss) {
        if (boss.getFalseKnightState() == FalseKnightState.DEAD) return;

        if (knight.getKnightHitBox().overlaps(boss.getMaceHitBox())) {
            knight.takeDamage(2);
        }
        else if (knight.getKnightHitBox().overlaps(boss.getBodyHitBox())) {
            knight.takeDamage(1);
        }
    }

    private void checkKnightAttackWithBoss(FalseKnight boss) {
        if (knight.getActionState() != com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState.ATTACK) {
            return;
        }

        if (boss.getFalseKnightState() == FalseKnightState.DEAD) {
            return;
        }

        Rectangle attackHitbox = new Rectangle();
        float attackRange = 80f;

        if (knight.getDirection() == Direction.RIGHT) {
            attackHitbox.set(knight.getPosition().x + 30, knight.getPosition().y, attackRange, 40);
        } else {
            attackHitbox.set(knight.getPosition().x - attackRange, knight.getPosition().y, attackRange, 40);
        }

        if (attackHitbox.overlaps(boss.getBodyHitBox())) {
            knight.applyAttackRecoil();
            boss.takeDamage(1);

            // 🌟 ۱۱ واحد سول در صورت حمله موفق به باس
            knight.addSoul(11);
        }
    }

    private void checkProjectiles(ArrayList<Projectile> activeProjectiles, List<Enemy> enemies, FalseKnight falseKnight) {
        for (Projectile proj : activeProjectiles) {
            if (!proj.isActive()) continue;

            if (proj.isFriendly()) {
                if (enemies != null) {
                    for (Enemy enemy : enemies) {
                        if (enemy.getState() == EnemyState.DEAD) continue;
                        if (proj.getHitbox().overlaps(enemy.getEnemyHitBox())) {
                            enemy.takeDamage(proj.getDamage());
                            break;
                        }
                    }
                }
                if (proj.isActive() && falseKnight != null && falseKnight.getFalseKnightState() != FalseKnightState.DEAD) {
                    if (proj.getHitbox().overlaps(falseKnight.getBodyHitBox())) {
                        falseKnight.takeDamage(proj.getDamage());
                        proj.deactivate();
                    }
                }
            } else {
                if (proj.getHitbox().overlaps(knight.getKnightHitBox())) {
                    knight.takeDamage(proj.getDamage());
                    proj.deactivate();
                }
            }
        }
    }
}
