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

    /**
     * ۲. برخورد ضربه شمشیر شوالیه به دشمنان (دمیج خوردن دشمنان و ناک‌بک آنها)
     */
    private void checkKnightAttackWithEnemies() {
        // فقط در صورتی چک کن که شوالیه واقعاً در حال حمله باشد (ActionState.ATTACK)
        if (knight.getActionState() != com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState.ATTACK) {
            return;
        }

        List<Enemy> enemies = room.getActiveEnemies();

        // ساخت هیت‌باکس فرضی برای شمشیر بر اساس جهت نگاه شوالیه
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
            }
        }
    }

    private void checkKnightWithBoss(FalseKnight boss) {
        // اگر باس مرده کلاً برخوردی ثبت نکن
        if (boss.getFalseKnightState() == FalseKnightState.DEAD) return;

        // الف) برخورد شوالیه با گرز باس (هنگام کوبیدن) -> دمیج دو برابر (مثلاً ۲ ماسک)
        // 🌟 گرز را اول چک می‌کنیم چون اولویت و دمیج بیشتری دارد
        if (knight.getKnightHitBox().overlaps(boss.getMaceHitBox())) {
            knight.takeDamage(2);
        }
        // ب) برخورد شوالیه با بدنه (زره) باس -> دمیج معمولی (۱ ماسک)
        // 🌟 حتماً else if می‌ذاریم تا اگه گرز بهش خورد، دیگه زره همزمان بهش دمیج نده!
        else if (knight.getKnightHitBox().overlaps(boss.getBodyHitBox())) {
            knight.takeDamage(1);
        }
    }

    private void checkKnightAttackWithBoss(FalseKnight boss) {
        // فقط وقتی چک کن که پلیر دکمه اتک رو زده باشه
        if (knight.getActionState() != com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState.ATTACK) {
            return;
        }

        // دفاع دولایه: اگر باس مرده، ضربه زدن به جنازه‌اش باعث عقب پریدن شوالیه نشود!
        if (boss.getFalseKnightState() == FalseKnightState.DEAD) {
            return;
        }

        // ساخت هیت‌باکس شمشیر شوالیه (دقیقاً مثل کدی که برای ماب‌های معمولی نوشتی)
        Rectangle attackHitbox = new Rectangle();
        float attackRange = 80f;

        if (knight.getDirection() == Direction.RIGHT) {
            attackHitbox.set(knight.getPosition().x + 30, knight.getPosition().y, attackRange, 40);
        } else {
            attackHitbox.set(knight.getPosition().x - attackRange, knight.getPosition().y, attackRange, 40);
        }

        // اگر شمشیر شوالیه به زره باس برخورد کرد
        if (attackHitbox.overlaps(boss.getBodyHitBox())) {
            knight.applyAttackRecoil(); // شوالیه به عقب رانده می‌شود
            boss.takeDamage(1);         // باس ۱ واحد دمیج می‌خورد
        }
    }

    private void checkProjectiles(ArrayList<Projectile> activeProjectiles, List<Enemy> enemies, FalseKnight falseKnight) {
        //&& اینی که پرتابه به مانع هورده یا نه رو یادت نره( واسه اون پرتابع knigth  هم بعدا ببین وقتی میخوره متوقف میشه یا نه)
        for (Projectile proj : activeProjectiles) {

            // اگر پرتابه قبلاً تو همین فریم به جایی خورده و غیرفعال شده، ازش رد شو
            if (!proj.isActive()) continue;

            if (proj.isFriendly()) {
                // ۱. پرتابه‌های شوالیه (Vengeful Spirit و ...)

                // الف) بررسی برخورد با دشمنان معمولی
                if (enemies != null) {
                    for (Enemy enemy : enemies) {
                        if (enemy.getState() == EnemyState.DEAD) continue; // به جنازه دشمنان تیر نزنیم

                        if (proj.getHitbox().overlaps(enemy.getEnemyHitBox())) {
                            enemy.takeDamage(proj.getDamage());
                            break; // چون پرتابه نابود شده، نیازی نیست بقیه دشمنان را چک کنیم
                        }
                    }
                }

                // ب) بررسی برخورد با باس فایت (به شرطی که پرتابه هنوز فعال باشد)
                // شرط proj.isActive() اینجا حیاتی است! تا اگر تیر به یک دشمن معمولی خورد، از بدن او رد نشود و به باس هم نخورد.
                if (proj.isActive() && falseKnight != null && falseKnight.getFalseKnightState() != FalseKnightState.DEAD) {
                    if (proj.getHitbox().overlaps(falseKnight.getBodyHitBox())) {
                        falseKnight.takeDamage(proj.getDamage());
                        proj.deactivate();
                    }
                }

            } else {
                // ۲. پرتابه‌های دشمنان و موج‌های باس (Wave)

                if (proj.getHitbox().overlaps(knight.getKnightHitBox())) {
                    knight.takeDamage(proj.getDamage());
                    proj.deactivate();
                }
            }
        }
    }

}
