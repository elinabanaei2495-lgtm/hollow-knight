package com.workshop.views.animationManager;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.MovementState;
import com.workshop.views.animationManager.enums.KnightAnimationData;

public class KnightAnimator extends BaseAnimator {

    private final Animation<TextureRegion> idleAnimation;
    private final Animation<TextureRegion> runAnimation;
    private final Animation<TextureRegion> jumpAnimation;
    private final Animation<TextureRegion> fallAnimation;
    private final Animation<TextureRegion> doubleJumpAnimation;

    private final Animation<TextureRegion> attackAnimation;
    private final Animation<TextureRegion> runAttackAnimation;
    private final Animation<TextureRegion> airAttackAnimation;
    private final Animation<TextureRegion> upAttackAnimation;
    private final Animation<TextureRegion> downAttackAnimation;
    private final Animation<TextureRegion> dashAnimation;
    private final Animation<TextureRegion> hitAnimation;
    private final Animation<TextureRegion> deadAnimation;

    private final Animation<TextureRegion> focusAnimation;

    private float stateTime = 0f;
    private Animation<TextureRegion> currentAnimation;

    public KnightAnimator() {
        idleAnimation = createAnimation(KnightAnimationData.IDLE, 0.1f);
        runAnimation = createAnimation(KnightAnimationData.RUN, 0.1f);
        jumpAnimation = createAnimation(KnightAnimationData.JUMP, 0.1f);
        fallAnimation = createAnimation(KnightAnimationData.FALL, 0.1f);
        doubleJumpAnimation = createAnimation(KnightAnimationData.DOUBLE_JUMP, 0.1f);

        attackAnimation = createAnimation(KnightAnimationData.ATTACK, 0.1f);
        runAttackAnimation = createAnimation(KnightAnimationData.RUN_ATTACK, 0.1f);
        airAttackAnimation = createAnimation(KnightAnimationData.AIR_ATTACK, 0.1f);
        upAttackAnimation = createAnimation(KnightAnimationData.UP_ATTACK, 0.1f);
        downAttackAnimation = createAnimation(KnightAnimationData.DOWN_ATTACK, 0.1f);

        dashAnimation = createAnimation(KnightAnimationData.DASH, 0.08f);
        hitAnimation = createAnimation(KnightAnimationData.HIT, 0.1f);
        deadAnimation = createAnimation(KnightAnimationData.DEAD, 0.15f);

        focusAnimation = createAnimation(KnightAnimationData.FOCUS, 0.1f);

        currentAnimation = idleAnimation;
    }

    public void render(SpriteBatch batch, HollowKnight knight, float delta) {
        Animation<TextureRegion> nextAnimation = getAppropriateAnimation(knight);

        if (nextAnimation != currentAnimation) {
            currentAnimation = nextAnimation;
            stateTime = 0f;
        } else {
            if (knight.getActionState() != ActionState.CAST_SPELL) {
                stateTime += delta;
            }
        }

        boolean isLooping = isAnimationLooping(knight);
        TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, isLooping);

        boolean isFacingRight = knight.getDirection() == Direction.RIGHT;
        if (currentFrame.isFlipX() != isFacingRight) {
            currentFrame.flip(true, false);
        }

        float scale = 1.4f;

        float hitBoxX = knight.getKnightHitBox().x;
        float hitBoxY = knight.getKnightHitBox().y;
        float hitBoxWidth = knight.getKnightHitBox().width;
        float hitBoxHeight = knight.getKnightHitBox().height;

        float drawWidth = hitBoxWidth * scale;
        float drawHeight = hitBoxHeight * scale;

        float drawX = hitBoxX - (drawWidth - hitBoxWidth) / 2f;
        float drawY = hitBoxY;

        if (knight.getActionState() == ActionState.DEAD || knight.isHitFlashVisible()) {
            batch.draw(
                currentFrame,
                drawX,
                drawY,
                drawWidth,
                drawHeight
            );
        }
    }

    private Animation<TextureRegion> getAppropriateAnimation(HollowKnight knight) {
        ActionState action = knight.getActionState();
        MovementState movement = knight.getMovementState();

        if (action == ActionState.CAST_SPELL) {
            return currentAnimation;
        }

        if (action == ActionState.DEAD) return deadAnimation;
        if (action == ActionState.HIT) return hitAnimation;
        if (action == ActionState.DASH) return dashAnimation;
        if (action == ActionState.FOCUS) return focusAnimation;

        if (action == ActionState.ATTACK_UP) return upAttackAnimation;
        if (action == ActionState.ATTACK_DOWN) return downAttackAnimation;

        if (action == ActionState.ATTACK) {

            if (movement == MovementState.JUMP || movement == MovementState.DOUBLE_JUMP || movement == MovementState.FALL) {
                return airAttackAnimation;
            }

            if (movement == MovementState.RUN || movement == MovementState.WALK) {
                return runAttackAnimation;
            }
            return attackAnimation;
        }

        if (movement == MovementState.FALL) return fallAnimation;
        if (movement == MovementState.DOUBLE_JUMP) return doubleJumpAnimation;
        if (movement == MovementState.JUMP) return jumpAnimation;
        if (movement == MovementState.RUN || movement == MovementState.WALK) return runAnimation;

        return idleAnimation;
    }

    private boolean isAnimationLooping(HollowKnight knight) {
        ActionState action = knight.getActionState();
        MovementState movement = knight.getMovementState();

        if (action == ActionState.ATTACK ||
            action == ActionState.ATTACK_UP ||
            action == ActionState.ATTACK_DOWN ||
            action == ActionState.DASH ||
            action == ActionState.HIT ||
            action == ActionState.DEAD) {
            return false;
        }

        if (movement == MovementState.JUMP ||
            movement == MovementState.DOUBLE_JUMP ||
            movement == MovementState.FALL) {
            return false;
        }

        return true;
    }
}
