package com.workshop.views.animationManager;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.workshop.models.gameModels.entities.projectiles.HowlingWraiths;
import com.workshop.models.gameModels.entities.projectiles.Projectile;
import com.workshop.models.gameModels.entities.projectiles.VengefulSpirit;

import java.util.HashMap;
import java.util.Map;

public class ProjectileAnimator {

    // نگهداری انیمیشن‌ها برای هر نوع پرتابه
    private final Map<Class<? extends Projectile>, Animation<TextureRegion>> animations = new HashMap<>();
    private final Map<Class<? extends Projectile>, Float> stateTimes = new HashMap<>();

    public ProjectileAnimator() {
        // فرض: فریم‌ها در یک عکس و در ستون‌ها چیده شده‌اند (مثلا 4 فریم)
        animations.put(VengefulSpirit.class, createAnimation("assets/animations/Projectile/SoulBall.png", 4, 0.15f));
        animations.put(HowlingWraiths.class, createAnimation("assets/animations/Effects/SoulScream.png", 13, 0.12f));
    }

    private Animation<TextureRegion> createAnimation(String path, int frameCount, float frameDuration) {
        Texture tex = new Texture(path);
        int frameWidth = tex.getWidth() / frameCount;
        int frameHeight = tex.getHeight();

        TextureRegion[][] tmp = TextureRegion.split(tex, frameWidth, frameHeight);

        // تبدیل به آرایه معمولی
        TextureRegion[] frames = new TextureRegion[frameCount];
        int index = 0;
        for (int i = 0; i < tmp.length; i++) {
            for (int j = 0; j < tmp[i].length; j++) {
                if (index < frameCount) {
                    frames[index++] = tmp[i][j];
                }
            }
        }

        // 🌟 راه حل اصلی: استفاده از متد استاتیک برای ساخت انیمیشن یا کست کردن صریح
        // اگر باز هم ارور داد، از کلاس Array خودِ libGDX استفاده می‌کنیم که امن‌تر است
        com.badlogic.gdx.utils.Array<TextureRegion> framesArray = new com.badlogic.gdx.utils.Array<>(frames);

        return new Animation<TextureRegion>(frameDuration, framesArray, Animation.PlayMode.NORMAL);
    }

    public void render(SpriteBatch batch, Projectile proj, float delta) {
        Class<? extends Projectile> projClass = proj.getClass();
        Animation<TextureRegion> anim = animations.get(projClass);

        if (anim != null) {
            // آپدیت زمان انیمیشن برای این پرتابه خاص
            float stateTime = stateTimes.getOrDefault(projClass, 0f) + delta;
            stateTimes.put(projClass, stateTime);

            // گرفتن فریم (کلمه کلیدی isAnimationFinished فریم آخر را ثابت نگه می‌دارد)
            TextureRegion currentFrame = anim.getKeyFrame(stateTime, false);

            batch.draw(currentFrame, proj.getHitbox().x, proj.getHitbox().y,
                proj.getHitbox().width, proj.getHitbox().height);
        }
    }

    public void dispose() {
        for (Animation<TextureRegion> anim : animations.values()) {
            anim.getKeyFrames()[0].getTexture().dispose();
        }
    }
}
