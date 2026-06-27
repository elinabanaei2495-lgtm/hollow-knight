package com.workshop.services;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.workshop.models.gameModels.entities.livings.CombatLiving;
import com.workshop.models.gameModels.worlds.SolidBlock;
import com.workshop.services.PhysicState;

public class PhysicsService {

    private final float GRAVITY = 1500f;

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

        // ترفند حرفه‌ای: ساخت یک هیت‌باکس موقت که از بالا و پایین ۲ پیکسل کوتاه‌تر است
        // این کار باعث می‌شود شوالیه هنگام راه رفتن روی زمین، به درزِ بین بلوک‌های کف گیر نکند
        Rectangle horizHitbox = new Rectangle(hitbox.x, hitbox.y + 1, hitbox.width, hitbox.height - 4);

        for (SolidBlock block : mapBlocks) {
            if (horizHitbox.overlaps(block.getBounds())) {

                if (block.isDeadly() && entity != null) {
                    entity.takeDamage(1);
                    continue;
                }

                // ثبت برخورد و هُل دادن کاراکتر به بیرون
                if (vel.x > 0) {
                    pos.x = block.getBounds().x - hitbox.width;
                    if (entity != null) entity.activePhysicStates.add(PhysicState.WALL_RIGHT);
                } else if (vel.x < 0) {
                    pos.x = block.getBounds().x + block.getBounds().width;
                    if (entity != null) entity.activePhysicStates.add(PhysicState.WALL_LEFT);
                }

                vel.x = 0;
                hitbox.setX(pos.x);       // آپدیت هیت‌باکس اصلی
                horizHitbox.setX(pos.x);  // آپدیت هیت‌باکس موقت برای بلوک‌های بعدی در این حلقه
            }
        }
    }

    private void applyVerticalPhysics(Vector2 pos, Vector2 vel, Rectangle hitbox, CombatLiving entity, Array<SolidBlock> mapBlocks, float delta, boolean applyGravity) {

        if (applyGravity) {
            vel.y -= GRAVITY * delta;
        }

        pos.y += vel.y * delta;
        hitbox.setY(pos.y);

        // ترفند حرفه‌ای: ساخت هیت‌باکسی که از چپ و راست ۲ پیکسل لاغرتر است
        // تا هنگام پریدن نزدیک دیوارها، به درزِ بین بلوک‌های عمودی گیر نکند
        Rectangle vertHitbox = new Rectangle(hitbox.x + 2, hitbox.y, hitbox.width - 4, hitbox.height);

        for (SolidBlock block : mapBlocks) {
            if (vertHitbox.overlaps(block.getBounds())) {

                if (block.isDeadly() && entity != null) {
                    entity.takeDamage(1);
                    continue;
                }

                // --- جراحی اصلی اینجاست ---
                // محاسبه عمق نفوذ (Penetration Depth)
                float overlapTop = (hitbox.y + hitbox.height) - block.getBounds().y; // چقدر سر شوالیه گیر کرده در بلوکِ بالایی
                float overlapBottom = (block.getBounds().y + block.getBounds().height) - hitbox.y; // چقدر پای شوالیه گیر کرده در بلوکِ پایینی

                // مقایسه می‌کنیم: کدوم بخش کمتر نفوذ کرده؟ همون جهتِ برخورد واقعیه!
                if (overlapTop < overlapBottom) {
                    // سر شوالیه به سقف خورده
                    pos.y = block.getBounds().y - hitbox.height;
                    vel.y = 0; // متوقف کردن پرش
                    if (entity != null) entity.activePhysicStates.add(PhysicState.CEILING);
                } else {
                    // پای شوالیه به زمین خورده (لندینگ)
                    pos.y = block.getBounds().y + block.getBounds().height;
                    vel.y = 0; // متوقف کردن سقوط
                    if (entity != null) entity.activePhysicStates.add(PhysicState.GROUND);
                }

                // آپدیت کردن هیت‌باکس‌ها بعد از اصلاحِ موقعیت
                hitbox.setY(pos.y);
                vertHitbox.setY(pos.y);
            }
        }
    }
}
