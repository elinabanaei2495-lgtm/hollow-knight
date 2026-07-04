package com.workshop.views.animationManager;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.workshop.models.gameModels.entities.projectiles.HowlingWraiths;
import com.workshop.models.gameModels.entities.projectiles.Projectile;
import com.workshop.models.gameModels.entities.projectiles.VengefulSpirit;

public class ProjectileAnimator {

    private final TextureRegion vengefulSpiritRegion;
    private final TextureRegion howlingWraithsRegion;

    public ProjectileAnimator() {
        // مسیر عکس را با فایل‌های خودت هماهنگ کن
        Texture vnTex = new Texture("assets/Inventory & UI/Spell, Vengeful Spirit - Inv_0025_spell_fireball_01.png");
        vengefulSpiritRegion = new TextureRegion(vnTex);
        Texture hwTex = new Texture("assets/Inventory & UI/Spell, Howling Wraiths - Inv_0024_spell_scream_01.png");
        howlingWraithsRegion = new TextureRegion(hwTex);
    }

    public void render(SpriteBatch batch, Projectile proj) {
        TextureRegion currentFrame = null;

        // ۱. تشخیص نوع پرتابه
        if (proj instanceof VengefulSpirit) {
            currentFrame = vengefulSpiritRegion;
        }
        else if (proj instanceof HowlingWraiths) { // 🌟 اگر جادوی زوزه‌کش بود
            currentFrame = howlingWraithsRegion;
        }

        if (currentFrame != null) {

            // ۲. منطق چرخش فقط برای پرتابه‌هایی که حرکت می‌کنند (سرعت مخالف صفر دارند)
            if (proj.getVelocity() != 0) {
                boolean isMovingRight = proj.getVelocity() > 0;
                if (currentFrame.isFlipX() != isMovingRight) {
                    currentFrame.flip(true, false);
                }
            }

            // ۳. رسم عکس دقیقاً روی هیت‌باکس (که تو کلاس خودش تنظیم شده)
            batch.draw(
                currentFrame,
                proj.getHitbox().x,
                proj.getHitbox().y,
                proj.getHitbox().width,
                proj.getHitbox().height
            );
        }
    }

    public void dispose() {
        // آزادسازی مموری
        vengefulSpiritRegion.getTexture().dispose();
        howlingWraithsRegion.getTexture().dispose(); // 🌟 پاکسازی عکس جدید
    }
}
