package com.workshop.views.animationManager;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.views.animationManager.enums.GuardianCrystalAnimationData;

public class LaserEffectAnimator extends BaseAnimator {

    private static final float VERTICAL_OVERDRAW = 10f;

    private final Animation<TextureRegion> beamAnimation;
    private float stateTime = 0f;

    public LaserEffectAnimator() {
        beamAnimation = createAnimation(GuardianCrystalAnimationData.LASER_BEAM, 0.06f);
    }

    public void render(SpriteBatch batch, Rectangle laserBox, boolean facingRight, float delta) {
        stateTime += delta;
        TextureRegion currentFrame = beamAnimation.getKeyFrame(stateTime, true);

        if (currentFrame.isFlipX() == facingRight) {
            currentFrame.flip(true, false);
        }

        batch.draw(
            currentFrame,
            laserBox.x,
            laserBox.y - VERTICAL_OVERDRAW,
            laserBox.width,
            laserBox.height + 2 * VERTICAL_OVERDRAW
        );
    }
}
