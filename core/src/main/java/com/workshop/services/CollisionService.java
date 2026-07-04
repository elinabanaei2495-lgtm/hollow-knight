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
            checkProjectiles(activeProjectiles, room.getActiveEnemies(), falseKnight);
        }
    }

    private void checkKnightWithEnemies() {
        List<Enemy> enemies = room.getActiveEnemies();
        for (Enemy enemy : enemies) {
            // 🌟 باگ اول: اگر دشمن مرده یا در حال مرگه، نه ضربه می‌زنه نه درگیر میشه
            if (enemy.getState() == EnemyState.DEAD || enemy.getState() == EnemyState.DYING) {
                continue;
            }

            if (knight.getKnightHitBox().overlaps(enemy.getEnemyHitBox())) {
                enemy.collideWithKnight(knight.getPosition());

                // 🌟 باگ دوم: پاس دادنِ مرکزِ افقیِ دشمن برای پرتابِ درستِ شوالیه
                float enemyCenterX = enemy.getPosition().x + (enemy.getEnemyHitBox().width / 2f);
                knight.takeDamage(enemy.getAmountOfDamage(), enemyCenterX);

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
            // 🌟 حل باگ اره برقی! وضعیت HIT دوباره اضافه شد
            if (enemy.getState() == EnemyState.HIT ||
                enemy.getState() == EnemyState.DEAD ||
                enemy.getState() == EnemyState.DYING) {
                continue;
            }

            if (attackHitbox.overlaps(enemy.getEnemyHitBox())) {
                knight.applyAttackRecoil();
                enemy.takeDamage(knight.getNailDamage());
                knight.addSoul(knight.getSoulGain());
            }
        }
    }

    private void checkKnightWithBoss(FalseKnight boss) {
        if (boss.getFalseKnightState() == FalseKnightState.DEAD) return;

        float bossCenterX = boss.getPosition().x + (boss.getBodyHitBox().width / 2f);

        if (knight.getKnightHitBox().overlaps(boss.getMaceHitBox())) {
            knight.takeDamage(2, bossCenterX); // 🌟 استفاده از متد جدید
        }
        else if (knight.getKnightHitBox().overlaps(boss.getBodyHitBox())) {
            knight.takeDamage(1, bossCenterX); // 🌟 استفاده از متد جدید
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
            boss.takeDamage(knight.getNailDamage());
            knight.addSoul(knight.getSoulGain());
        }
    }

    private void checkProjectiles(ArrayList<Projectile> activeProjectiles, List<Enemy> enemies, FalseKnight falseKnight) {
        for (Projectile proj : activeProjectiles) {
            if (!proj.isActive()) continue;

            if (proj.isFriendly()) {
                if (enemies != null) {
                    for (Enemy enemy : enemies) {
                        if (enemy.getState() == EnemyState.DEAD || enemy.getState() == EnemyState.DYING) continue;

                        if (proj.getHitbox().overlaps(enemy.getEnemyHitBox())) {

                            if (proj instanceof com.workshop.models.gameModels.entities.projectiles.HowlingWraiths) {
                                if (((com.workshop.models.gameModels.entities.projectiles.HowlingWraiths) proj).isPulseActive()) {
                                    enemy.takeDamage(proj.getDamage());
                                }
                                continue;
                            } else {
                                enemy.takeDamage(proj.getDamage());
                                if (proj.isPiercing()) continue;
                                else { proj.deactivate(); break; }
                            }
                        }
                    }
                }
                if (proj.isActive() && falseKnight != null && falseKnight.getFalseKnightState() != FalseKnightState.DEAD) {
                    if (proj.getHitbox().overlaps(falseKnight.getBodyHitBox())) {
                        if (proj instanceof com.workshop.models.gameModels.entities.projectiles.HowlingWraiths) {
                            if (((com.workshop.models.gameModels.entities.projectiles.HowlingWraiths) proj).isPulseActive()) {
                                falseKnight.takeDamage(proj.getDamage());
                            }
                        } else {
                            falseKnight.takeDamage(proj.getDamage());
                            if (!proj.isPiercing()) proj.deactivate();
                        }
                    }
                }
            } else {
                if (proj.getHitbox().overlaps(knight.getKnightHitBox())) {
                    // 🌟 اگر تیر دشمن به شوالیه خورد، مرکزِ پرتابه رو به عنوان منبع پرتاب پاس میدیم
                    float projCenterX = proj.getHitbox().x + (proj.getHitbox().width / 2f);
                    knight.takeDamage(proj.getDamage(), projCenterX);
                    proj.deactivate();
                }
            }
        }
    }
}
