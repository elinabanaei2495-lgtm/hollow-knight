package com.workshop.views.animationManager;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.workshop.models.gameModels.entities.livings.zote.Zote;
import com.workshop.models.gameModels.entities.livings.zote.ZoteState;
import com.workshop.views.animationManager.enums.ZoteAnimationData;

public class ZoteAnimator extends BaseAnimator {

    private final Animation<TextureRegion> idleAnimation;
    private final Animation<TextureRegion> talkAnimation;
    private Animation<TextureRegion> currentAnimation;
    private float stateTime = 0f;

    public ZoteAnimator() {
        idleAnimation = createAnimation(ZoteAnimationData.IDLE, 0.1f);
        talkAnimation = createAnimation(ZoteAnimationData.TALK, 0.1f);
        currentAnimation = idleAnimation;
    }

    public void render(SpriteBatch batch, Zote zote, float delta) {
        Animation<TextureRegion> nextAnimation =
            (zote.getState() == ZoteState.TALK) ? talkAnimation : idleAnimation;

        if (nextAnimation != currentAnimation) {
            currentAnimation = nextAnimation;
            stateTime = 0f;
        } else {
            stateTime += delta;
        }

        TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, true);

        if (!currentFrame.isFlipX()) {
            currentFrame.flip(true, false);
        }
        float scale=1.6f;

        batch.draw(
            currentFrame,
            zote.getHitBox().x,
            zote.getHitBox().y,
            zote.getHitBox().width*scale,
            zote.getHitBox().height*scale
        );
    }
}
