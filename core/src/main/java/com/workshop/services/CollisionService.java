package com.workshop.services;

import com.badlogic.gdx.math.Rectangle;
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

    // --- تنظیمات لیزر گاردین کریستال ---
    private static final int LASER_DAMAGE = 1;
    private static final float LASER_UPWARD_LAUNCH_SPEED = 550f;

    // --- تنظیمات شمشیر شوالیه ---
    private static final float NAIL_RANGE_ON_ENEMIES = 60f;
    private static final float NAIL_RANGE_ON_BOSS = 80f;

    private final HollowKnight knight;
    private final Room room;

    public CollisionService(HollowKnight knight, Room room) {
        this.knight = knight;
        this.room = room;
    }

    public void update(float delta) {
        FalseKnight boss = room.getFalseKnight();

        checkEnemiesTouchingKnight();
        checkKnightAttackOnEnemies();
        checkPogoOnSpikes();

        if (boss != null) {
            checkBossTouchingKnight(boss);
            checkKnightAttackOnBoss(boss);
        }

        ArrayList<Projectile> projectiles = room.getActiveProjectiles();
        if (projectiles != null && !projectiles.isEmpty()) {
            checkProjectiles(projectiles, room.getActiveEnemies(), boss);
        }
    }

    // ==========================================
    // برخورد دشمن‌ها با شوالیه (بدنه + لیزر)
    // ==========================================

    private void checkEnemiesTouchingKnight() {
        for (Enemy enemy : room.getActiveEnemies()) {
            if (isDeadOrDying(enemy)) continue;

            // لیزر گاردین کریستال جدا از برخورد بدنه بررسی می‌شود
            if (enemy instanceof GuardianCrystal) {
                applyGuardianLaserIfHitsKnight((GuardianCrystal) enemy);
            }

            if (knight.getKnightHitBox().overlaps(enemy.getEnemyHitBox())) {
                enemy.collideWithKnight(knight.getPosition());

                // هنگام پوگو (ضربه رو به پایین روی هوا) برخورد بدنه به شوالیه دمیج نمی‌زند
                if (knight.isPogoSlashing()) continue;

                // مرکز افقی دشمن به عنوان منبع ضربه پاس داده می‌شود تا جهت ناک‌بک درست باشد
                float enemyCenterX = getCenterX(enemy.getEnemyHitBox());
                knight.takeDamage(enemy.getAmountOfDamage(), enemyCenterX);
                break;
            }
        }
    }

    /**
     * دمیج لیزر گاردین کریستال به شوالیه.
     * صدای دمیج داخل خود knight.takeDamage پخش می‌شود (EventType.TAKE_DAMAGE)
     * و در صورت اصابت، شوالیه کمی به بالا پرتاب می‌شود.
     */
    private void applyGuardianLaserIfHitsKnight(GuardianCrystal guardian) {
        if (!guardian.isFiring()) return;
        if (!guardian.getLaserHitBox().overlaps(knight.getKnightHitBox())) return;

        int hpBeforeHit = knight.getHp();
        float laserSourceCenterX = getCenterX(guardian.getEnemyHitBox());

        knight.takeDamage(LASER_DAMAGE, laserSourceCenterX);

        // پرتاب به بالا فقط وقتی که دمیج واقعا اعمال شده باشد (نه هنگام مصونیت یا مرگ)
        boolean damageWasApplied = knight.getHp() < hpBeforeHit;
        if (damageWasApplied && knight.getActionState() != ActionState.DEAD) {
            knight.getVelocity().y = LASER_UPWARD_LAUNCH_SPEED;
        }
    }

    // ==========================================
    // حمله شمشیر شوالیه به دشمن‌ها و باس
    // ==========================================

    private void checkKnightAttackOnEnemies() {
        if (!knight.isAttacking()) return;

        Rectangle nailHitbox = knight.buildNailHitbox(NAIL_RANGE_ON_ENEMIES);

        for (Enemy enemy : room.getActiveEnemies()) {
            // دشمنی که تازه ضربه خورده (HIT) تا پایان مصونیتش دوباره ضربه نمی‌خورد
            if (enemy.getState() == EnemyState.HIT || isDeadOrDying(enemy)) continue;

            if (nailHitbox.overlaps(enemy.getEnemyHitBox())) {
                applyNailHitReaction();
                enemy.takeDamage(knight.getNailDamage());
                knight.addSoul(knight.getSoulGain());
            }
        }
    }

    private void checkBossTouchingKnight(FalseKnight boss) {
        if (boss.getFalseKnightState() == FalseKnightState.DEAD) return;

        // هنگام پوگو برخورد با بدنه یا گرز باس به شوالیه دمیج نمی‌زند
        if (knight.isPogoSlashing()) return;

        float bossCenterX = getCenterX(boss.getBodyHitBox());

        if (knight.getKnightHitBox().overlaps(boss.getMaceHitBox())) {
            knight.takeDamage(2, bossCenterX);
        } else if (knight.getKnightHitBox().overlaps(boss.getBodyHitBox())) {
            knight.takeDamage(1, bossCenterX);
        }
    }

    private void checkKnightAttackOnBoss(FalseKnight boss) {
        if (!knight.isAttacking()) return;
        if (boss.getFalseKnightState() == FalseKnightState.DEAD) return;

        Rectangle nailHitbox = knight.buildNailHitbox(NAIL_RANGE_ON_BOSS);

        if (nailHitbox.overlaps(boss.getBodyHitBox())) {
            applyNailHitReaction();
            boss.takeDamage(knight.getNailDamage());
            knight.addSoul(knight.getSoulGain());
        }
    }

    // ==========================================
    // پرتابه‌ها
    // ==========================================

    private void checkProjectiles(ArrayList<Projectile> projectiles, List<Enemy> enemies, FalseKnight boss) {
        for (Projectile projectile : projectiles) {
            if (!projectile.isActive()) continue;

            if (projectile.isFriendly()) {
                hitEnemiesWithProjectile(projectile, enemies);
                hitBossWithProjectile(projectile, boss);
            } else {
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
                // این جادو فقط در لحظه پالس دمیج می‌زند و با برخورد غیرفعال نمی‌شود
                if (((HowlingWraiths) projectile).isPulseActive()) {
                    enemy.takeDamage(projectile.getDamage());
                }
                continue;
            }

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

        boss.takeDamage(projectile.getDamage());
        if (!projectile.isPiercing()) projectile.deactivate();
    }

    private void hitKnightWithProjectile(Projectile projectile) {
        if (!projectile.getHitbox().overlaps(knight.getKnightHitBox())) return;

        float projectileCenterX = getCenterX(projectile.getHitbox());
        knight.takeDamage(projectile.getDamage(), projectileCenterX);
        projectile.deactivate();
    }

    // ==========================================
    // ابزارهای کمکی
    // ==========================================

    // ==========================================
    // پوگو جامپ و واکنش اصابت شمشیر
    // ==========================================

    /** واکنش شوالیه به اصابت شمشیر: ضربه عادی ← ریکویل افقی، ضربه رو به پایین روی هوا ← پوگو */
    private void applyNailHitReaction() {
        if (knight.isPogoSlashing()) {
            knight.pogoBounce();
        } else if (knight.getActionState() == ActionState.ATTACK) {
            knight.applyAttackRecoil();
        }
    }

    /** پوگو روی تیغ‌ها: اگر شمشیر ضربه‌ی رو به پایین به بلوک کشنده برسد، بدون دمیج به بالا پرتاب می‌شود */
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
