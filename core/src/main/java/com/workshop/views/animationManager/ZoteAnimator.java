package com.workshop.views.animationManager;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.workshop.models.gameModels.entities.livings.zote.Zote;
import com.workshop.views.animationManager.enums.ZoteAnimationData;

/** انیماتور زوت: طبق سه مورد اول توضیحات فعلا فقط انیمیشن Idle دارد */
public class ZoteAnimator extends BaseAnimator {

    private final Animation<TextureRegion> idleAnimation;
    private float stateTime = 0f;

    public ZoteAnimator() {
        idleAnimation = createAnimation(ZoteAnimationData.IDLE, 0.1f);
        Object[] frames = idleAnimation.getKeyFrames();
        for (Object obj : frames) {
            if (obj instanceof TextureRegion) {
                ((TextureRegion) obj).flip(true, false);
            }
        }
    }

    public void render(SpriteBatch batch, Zote zote, float delta) {
        stateTime += delta;
        TextureRegion currentFrame = idleAnimation.getKeyFrame(stateTime, true);

        batch.draw(
            currentFrame,
            zote.getHitBox().x,
            zote.getHitBox().y,
            zote.getHitBox().width,
            zote.getHitBox().height
        );
    }
}
