package com.workshop.services;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.workshop.models.gameModels.entities.livings.CombatLiving;
import com.workshop.models.gameModels.worlds.SolidBlock;
import com.workshop.services.PhysicState;

public class PhysicsService {

    private final float GRAVITY = 1800f;

    public void applyPhysics(Vector2 pos, Vector2 vel, Rectangle hitbox, CombatLiving entity, Array<SolidBlock> mapBlocks, float delta, boolean applyGravity) {

        // ۱. پاک کردن وضعیت‌های فیزیکی فریم قبلی
        if (entity != null) {
            entity.activePhysicStates.clear();
        }

        // ۲. اعمال فیزیک و ثبت وضعیت‌های جدید
        applyHorizontalPhysics(pos, vel, hitbox, entity, mapBlocks, delta);
        applyVerticalPhysics(pos, vel, hitbox, entity, mapBlocks, delta, applyGravity);
    }

    private void applyHorizontalPhysics(Vector2 pos, Vector2 vel, Rectangle hitbox, CombatLiving entity, Array<SolidBlock> mapBlocks, float delta) {
        pos.x += vel.x * delta;
        hitbox.setX(pos.x);

        for (SolidBlock block : mapBlocks) {
            if (hitbox.overlaps(block.getBounds())) {

                // اگر به بلوک کشنده برخورد کرد
                if (block.isDeadly() && entity != null) {
                    entity.takeDamage(1);
                    continue;
                }

                // --- منطقِ جلوگیری از گیر کردن در درزها (Tolerance) ---
                // محاسبه میزان تداخل در محور X
                float overlapX = 0;
                if (vel.x > 0) {
                    overlapX = hitbox.x + hitbox.width - block.getBounds().x;
                } else if (vel.x < 0) {
                    overlapX = block.getBounds().x + block.getBounds().width - hitbox.x;
                }

                // اگر هم‌پوشانی کمتر از ۲ پیکسل است، به جای دیوار، آن را نادیده می‌گیریم (رد شدن از درز)
                if (overlapX < 3.0f) {
                    continue;
                }
                // ----------------------------------------------------

                // ثبت برخورد و اصلاح موقعیت
                if (vel.x > 0) {
                    pos.x = block.getBounds().x - hitbox.width;
                    if (entity != null) entity.activePhysicStates.add(PhysicState.WALL_RIGHT);
                } else if (vel.x < 0) {
                    pos.x = block.getBounds().x + block.getBounds().width;
                    if (entity != null) entity.activePhysicStates.add(PhysicState.WALL_LEFT);
                }

                vel.x = 0;
                hitbox.setX(pos.x);
            }
        }
    }

    private void applyVerticalPhysics(Vector2 pos, Vector2 vel, Rectangle hitbox, CombatLiving entity, Array<SolidBlock> mapBlocks, float delta, boolean applyGravity) {

        if (applyGravity) {
            vel.y -= GRAVITY * delta;
        }

        pos.y += vel.y * delta;
        hitbox.setY(pos.y);

        for (SolidBlock block : mapBlocks) {
            if (hitbox.overlaps(block.getBounds())) {

                // اگر به تیغ کشنده خورد
                if (block.isDeadly() && entity != null) {
                    entity.takeDamage(1);
                    continue;
                }

                // هندل کردن سقف و کف و ثبت در EnumSet
                if (vel.y < 0) {
                    pos.y = block.getBounds().y + block.getBounds().height;
                    if (entity != null) entity.activePhysicStates.add(PhysicState.GROUND);
                } else if (vel.y > 0) {
                    pos.y = block.getBounds().y - hitbox.height;
                    if (entity != null) entity.activePhysicStates.add(PhysicState.CEILING);
                }

                vel.y = 0;
                hitbox.setY(pos.y);
            }
        }
    }
}
