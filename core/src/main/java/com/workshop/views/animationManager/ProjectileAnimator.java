package com.workshop.views.animationManager;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.workshop.models.gameModels.entities.projectiles.HowlingWraiths;
import com.workshop.models.gameModels.entities.projectiles.Projectile;
import com.workshop.models.gameModels.entities.projectiles.VengefulSpirit;
import com.workshop.models.gameModels.entities.projectiles.Wave; // 🌟 ۱. ایمپورت کلاس موج

import java.util.HashMap;
import java.util.Map;

public class ProjectileAnimator {

    private final Map<Class<? extends Projectile>, Animation<TextureRegion>> animations = new HashMap<>();
    private final Map<Class<? extends Projectile>, Float> stateTimes = new HashMap<>();

    public ProjectileAnimator() {
        animations.put(VengefulSpirit.class, createAnimation("assets/animations/Projectile/SoulBall.png", 4, 0.15f));
        animations.put(HowlingWraiths.class, createAnimation("assets/animations/Effects/SoulScream.png", 13, 0.12f));
        animations.put(Wave.class, createAnimation("assets/animations/Projectile/ShockWave.png", 4, 0.1f));
    }

    private Animation<TextureRegion> createAnimation(String path, int frameCount, float frameDuration) {
        Texture tex = new Texture(path);
        int frameWidth = tex.getWidth() / frameCount;
        int frameHeight = tex.getHeight();

        TextureRegion[][] tmp = TextureRegion.split(tex, frameWidth, frameHeight);

        TextureRegion[] frames = new TextureRegion[frameCount];
        int index = 0;
        for (int i = 0; i < tmp.length; i++) {
            for (int j = 0; j < tmp[i].length; j++) {
                if (index < frameCount) {
                    frames[index++] = tmp[i][j];
                }
            }
        }

        com.badlogic.gdx.utils.Array<TextureRegion> framesArray = new com.badlogic.gdx.utils.Array<>(frames);
        return new Animation<TextureRegion>(frameDuration, framesArray, Animation.PlayMode.NORMAL);
    }

    public void render(SpriteBatch batch, Projectile proj, float delta) {
        Class<? extends Projectile> projClass = proj.getClass();
        Animation<TextureRegion> anim = animations.get(projClass);

        if (anim != null) {
            float stateTime = stateTimes.getOrDefault(projClass, 0f) + delta;
            stateTimes.put(projClass, stateTime);

            TextureRegion currentFrame = anim.getKeyFrame(stateTime, false);

            boolean isMovingLeft = proj.getVelocity() < 0;
            if (currentFrame.isFlipX() != isMovingLeft) {
                currentFrame.flip(true, false);
            }
            float scale= 1.4f;

            batch.draw(currentFrame, proj.getHitbox().x, proj.getHitbox().y,
                proj.getHitbox().width*scale, proj.getHitbox().height*scale);
        }
    }

    public void dispose() {
        for (Animation<TextureRegion> anim : animations.values()) {
            anim.getKeyFrames()[0].getTexture().dispose();
        }
    }
}
