package com.workshop.views.animationManager;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.views.animationManager.enums.AnimationMetaData;

import java.util.EnumMap;
import java.util.Map;

public class EnemyAnimator extends BaseAnimator {

    private final Map<EnemyState, Animation<TextureRegion>> animations;

    private Animation<TextureRegion> currentAnimation;
    private float stateTime = 0f;

    public EnemyAnimator(Map<EnemyState, AnimationMetaData> enemyDataMap, float frameDuration) {
        animations = new EnumMap<>(EnemyState.class);

        for (Map.Entry<EnemyState, AnimationMetaData> entry : enemyDataMap.entrySet()) {
            animations.put(entry.getKey(), createAnimation(entry.getValue(), frameDuration));
        }

    }

    public void render(SpriteBatch batch, Enemy enemy, float delta) {

         float scale=1.4f;
        EnemyState currentState = enemy.getState();

        Animation<TextureRegion> nextAnimation = animations.get(currentState);

        if (nextAnimation == null) {
            nextAnimation = animations.get(EnemyState.NORMAL_MOVING);
        }


        if (nextAnimation != currentAnimation) {
            currentAnimation = nextAnimation;
            stateTime = 0f;
        } else {
            stateTime += delta;
        }

        boolean isLooping = isAnimationLooping(currentState);
        TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, isLooping);

        boolean isFacingRight = enemy.isFacingRight();
        if (currentFrame.isFlipX() != isFacingRight) {
            currentFrame.flip(true, false);
        }

        float hitBoxX = enemy.getEnemyHitBox().x;
        float hitBoxY = enemy.getEnemyHitBox().y;
        float hitBoxWidth = enemy.getEnemyHitBox().width;
        float hitBoxHeight = enemy.getEnemyHitBox().height;

        float drawWidth = hitBoxWidth * scale;
        float drawHeight = hitBoxHeight * scale;

        float drawX = hitBoxX - (drawWidth - hitBoxWidth) / 2f;
        float drawY = hitBoxY;

        if (enemy.isHitFlashVisible()) {
            batch.draw(currentFrame, drawX, drawY, drawWidth, drawHeight);
        }
    }

    private boolean isAnimationLooping(EnemyState state) {
        if (state == EnemyState.DEAD ||
            state == EnemyState.HIT ||
            state == EnemyState.ATTACKING) {
            return false;
        }
        return true;
    }
}
