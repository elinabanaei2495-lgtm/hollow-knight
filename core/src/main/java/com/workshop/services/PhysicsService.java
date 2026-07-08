package com.workshop.services;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.workshop.models.gameModels.entities.livings.CombatLiving;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.projectiles.Projectile; // 🌟 ایمپورت کلاس پرتابه
import com.workshop.models.gameModels.worlds.SolidBlock;

public class PhysicsService {

    private final float GRAVITY = 1500f;

    public void applyPhysics(Vector2 pos, Vector2 vel, Rectangle hitbox, CombatLiving entity, Array<SolidBlock> mapBlocks, float delta, boolean applyGravity) {

        if (entity != null) {
            entity.activePhysicStates.clear();
        }

        applyHorizontalPhysics(pos, vel, hitbox, entity, mapBlocks, delta);
        applyVerticalPhysics(pos, vel, hitbox, entity, mapBlocks, delta, applyGravity);
    }

    /** حرکت آزاد در حالت چیت نوکلیپ: نه جاذبه اعمال می‌شود و نه برخورد با بلوک‌ها */
    public void applyNoclipMovement(Vector2 pos, Vector2 vel, Rectangle hitbox, CombatLiving entity, float delta) {
        if (entity != null) {
            entity.activePhysicStates.clear();
        }

        pos.x += vel.x * delta;
        pos.y += vel.y * delta;
        hitbox.setPosition(pos.x, pos.y);
    }

    private void applyHorizontalPhysics(Vector2 pos, Vector2 vel, Rectangle hitbox, CombatLiving entity, Array<SolidBlock> mapBlocks, float delta) {
        pos.x += vel.x * delta;
        hitbox.setX(pos.x);

        Rectangle horizHitbox = new Rectangle(hitbox.x, hitbox.y + 1, hitbox.width, hitbox.height - 4);

        for (SolidBlock block : mapBlocks) {
            if (horizHitbox.overlaps(block.getBounds())) {

                // برخورد با بلوک کُشنده (تیغ‌ها) در محور افقی
                if (block.isDeadly() && entity != null) {
                    // هنگام پوگو، تیغ به شوالیه دمیج نمی‌زند و او را به بالا پرتاب می‌کند
                    if (entity instanceof HollowKnight && ((HollowKnight) entity).isPogoSlashing()) {
                        ((HollowKnight) entity).pogoBounce();
                        return;
                    }

                    entity.takeDamage(1);

                    if (entity instanceof HollowKnight) {
                        resetToSafePosition(pos, vel, hitbox, (HollowKnight) entity);
                    }
                    return;
                }

                if (vel.x > 0) {
                    pos.x = block.getBounds().x - hitbox.width;
                    if (entity != null) entity.activePhysicStates.add(PhysicState.WALL_RIGHT);
                } else if (vel.x < 0) {
                    pos.x = block.getBounds().x + block.getBounds().width;
                    if (entity != null) entity.activePhysicStates.add(PhysicState.WALL_LEFT);
                }

                vel.x = 0;
                hitbox.setX(pos.x);
                horizHitbox.setX(pos.x);
            }
        }
    }

    private void applyVerticalPhysics(Vector2 pos, Vector2 vel, Rectangle hitbox, CombatLiving entity, Array<SolidBlock> mapBlocks, float delta, boolean applyGravity) {

        if (applyGravity) {
            vel.y -= GRAVITY * delta;
        }

        pos.y += vel.y * delta;
        hitbox.setY(pos.y);

        Rectangle vertHitbox = new Rectangle(hitbox.x + 2, hitbox.y, hitbox.width - 4, hitbox.height);

        for (SolidBlock block : mapBlocks) {
            if (vertHitbox.overlaps(block.getBounds())) {

                // برخورد با بلوک کُشنده (تیغ‌ها) در محور عمودی
                if (block.isDeadly() && entity != null) {
                    // هنگام پوگو، تیغ به شوالیه دمیج نمی‌زند و او را به بالا پرتاب می‌کند
                    if (entity instanceof HollowKnight && ((HollowKnight) entity).isPogoSlashing()) {
                        ((HollowKnight) entity).pogoBounce();
                        return;
                    }

                    entity.takeDamage(1);

                    if (entity instanceof HollowKnight) {
                        resetToSafePosition(pos, vel, hitbox, (HollowKnight) entity);
                    }
                    return;
                }

                float overlapTop = (hitbox.y + hitbox.height) - block.getBounds().y;
                float overlapBottom = (block.getBounds().y + block.getBounds().height) - hitbox.y;

                if (overlapTop < overlapBottom) {
                    pos.y = block.getBounds().y - hitbox.height;
                    vel.y = 0;
                    if (entity != null) entity.activePhysicStates.add(PhysicState.CEILING);
                } else {
                    pos.y = block.getBounds().y + block.getBounds().height;
                    vel.y = 0;
                    if (entity != null) {
                        entity.activePhysicStates.add(PhysicState.GROUND);

                        // ذخیره نقطه‌ی امن فقط برای شوالیه
                        if (entity instanceof HollowKnight) {
                            ((HollowKnight) entity).saveSafePosition(pos.x, pos.y);
                        }
                    }
                }

                hitbox.setY(pos.y);
                vertHitbox.setY(pos.y);
            }
        }
    }

    private void resetToSafePosition(Vector2 pos, Vector2 vel, Rectangle hitbox, HollowKnight knight) {
        if (knight.getLastSafePosition() != null) {
            pos.set(knight.getLastSafePosition());
            vel.set(0, 0);
            hitbox.setPosition(pos.x, pos.y);
        }
    }

    // 🌟 متد بررسی برخورد پرتابه‌ها با دیوارهای محیطی
    public void checkProjectileWallCollision(Projectile projectile, Array<SolidBlock> mapBlocks) {
        if (!projectile.isActive()) return;
        if (projectile instanceof com.workshop.models.gameModels.entities.projectiles.HowlingWraiths) {
            return; // خروج فوری از متد
        }

        for (SolidBlock block : mapBlocks) {
            if (projectile.getHitbox().overlaps(block.getBounds())) {
                projectile.deactivate(); // پرتابه به دیوار خورد و نابود شد
                break;
            }
        }
    }
}
