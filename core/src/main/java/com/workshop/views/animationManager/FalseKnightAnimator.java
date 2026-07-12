package com.workshop.views.animationManager;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnightState;
import com.workshop.views.animationManager.enums.FalseKnightAnimationData;

public class FalseKnightAnimator extends BaseAnimator {

    private final Animation<TextureRegion> idleAnimation;
    private final Animation<TextureRegion> maceSlamToKnightAnimation;
    private final Animation<TextureRegion> maceSlamToFloorAnimation;
    private final Animation<TextureRegion> chargeRunAnimation;
    private final Animation<TextureRegion> leapAnimation;
    private final Animation<TextureRegion> stunnedAnimation;
    private final Animation<TextureRegion> stunnedHitAnimation;
    private final Animation<TextureRegion> hitAnimation;
    private final Animation<TextureRegion> deadAnimation;

    private float stateTime = 0f;
    private Animation<TextureRegion> currentAnimation;

    public FalseKnightAnimator() {

        idleAnimation = createAnimation(FalseKnightAnimationData.IDlE, 0.1f);
        maceSlamToKnightAnimation = createAnimation(FalseKnightAnimationData.MACE_SLAM_TO_KNIGHT, 0.1f);
        maceSlamToFloorAnimation = createAnimation(FalseKnightAnimationData.MACE_SLAM_TO_FLOOR, 0.1f);
        chargeRunAnimation = createAnimation(FalseKnightAnimationData.CHARGE_RUN, 0.08f);
        leapAnimation = createAnimation(FalseKnightAnimationData.LEAP, 0.1f);
        stunnedAnimation = createAnimation(FalseKnightAnimationData.STUNNED, 0.1f);
        stunnedHitAnimation = createAnimation(FalseKnightAnimationData.STUNNED_HIT, 0.1f);
        hitAnimation = createAnimation(FalseKnightAnimationData.HIT, 0.1f);
        deadAnimation = createAnimation(FalseKnightAnimationData.DEAD, 0.15f);

        currentAnimation = idleAnimation;
    }

    public void render(SpriteBatch batch, FalseKnight boss, float delta) {
        Animation<TextureRegion> nextAnimation = getAppropriateAnimation(boss);

        if (nextAnimation != currentAnimation) {
            currentAnimation = nextAnimation;
            stateTime = 0f;
        } else {
            stateTime += delta;
        }

        boolean isLooping = isAnimationLooping(boss);
        TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, isLooping);

        boolean isFacingRight = boss.getDirection() == Direction.RIGHT;
        if (currentFrame.isFlipX() != isFacingRight) {
            currentFrame.flip(true, false);
        }

        float scale = 1.8f;

        float hitBoxX = boss.getBodyHitBox().x;
        float hitBoxY = boss.getBodyHitBox().y;
        float hitBoxWidth = boss.getBodyHitBox().width;
        float hitBoxHeight = boss.getBodyHitBox().height;

        float drawWidth = hitBoxWidth * scale;
        float drawHeight = hitBoxHeight * scale;

        float drawX = hitBoxX - (drawWidth - hitBoxWidth) / 2f;
        float drawY = hitBoxY;

        if (boss.getFalseKnightState() == FalseKnightState.DEAD || boss.isHitFlashVisible()) {
            batch.draw(currentFrame, drawX, drawY, drawWidth, drawHeight);
        }
    }

    private Animation<TextureRegion> getAppropriateAnimation(FalseKnight boss) {
        FalseKnightState state = boss.getFalseKnightState();

        switch (state) {
            case DEAD: return deadAnimation;
            case HIT: return hitAnimation;
            case MACE_SLAM_TO_KNIGHT: return maceSlamToKnightAnimation;
            case MACE_SLAM_TO_FLOOR: return maceSlamToFloorAnimation;
            case LEAP: return leapAnimation;
            case CHARGE_RUN: return chargeRunAnimation;
            case STUNNED: return stunnedAnimation;
            case STUNNED_HIT: return stunnedHitAnimation;
            case IDLE:
            default:
                return idleAnimation;
        }
    }

    private boolean isAnimationLooping(FalseKnight boss) {
        FalseKnightState state = boss.getFalseKnightState();

        if (state == FalseKnightState.DEAD ||
            state == FalseKnightState.HIT ||
            state == FalseKnightState.MACE_SLAM_TO_KNIGHT ||
            state == FalseKnightState.MACE_SLAM_TO_FLOOR ||
            state == FalseKnightState.LEAP ||
            state == FalseKnightState.STUNNED_HIT) {
            return false;
        }

        return true;
    }
}
