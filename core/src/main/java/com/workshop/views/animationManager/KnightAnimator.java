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
    private final Animation<TextureRegion> dashAnimation;
    private final Animation<TextureRegion> hitAnimation;
    private final Animation<TextureRegion> deadAnimation;

    private float stateTime = 0f;
    private Animation<TextureRegion> currentAnimation;

    public KnightAnimator() {
        // لود خودکار تکسچرها و فریم‌ها توسط متد createAnimation کلاس پدر
        idleAnimation = createAnimation(KnightAnimationData.IDLE, 0.1f);
        runAnimation = createAnimation(KnightAnimationData.RUN, 0.1f);
        jumpAnimation = createAnimation(KnightAnimationData.JUMP, 0.1f);
        fallAnimation = createAnimation(KnightAnimationData.FALL, 0.1f);
        doubleJumpAnimation = createAnimation(KnightAnimationData.DOUBLE_JUMP, 0.1f);

        attackAnimation = createAnimation(KnightAnimationData.ATTACK, 0.05f);
        runAttackAnimation = createAnimation(KnightAnimationData.RUN_ATTACK, 0.05f);
        airAttackAnimation = createAnimation(KnightAnimationData.AIR_ATTACK, 0.05f);

        dashAnimation = createAnimation(KnightAnimationData.DASH, 0.08f);
        hitAnimation = createAnimation(KnightAnimationData.HIT, 0.1f);
        deadAnimation = createAnimation(KnightAnimationData.DEAD, 0.15f);

        currentAnimation = idleAnimation;
    }

    public void render(SpriteBatch batch, HollowKnight knight, float delta) {
        // ۱. تشخیص انیمیشن مناسب فریم فعلی بر اساس ماشین‌های وضعیت ترکیبی شوالیه
        Animation<TextureRegion> nextAnimation = getAppropriateAnimation(knight);

        // ۲. ریست کردن تایمر در صورت تغییر انیمیشن برای جلوگیری از پرش فریم
        if (nextAnimation != currentAnimation) {
            currentAnimation = nextAnimation;
            stateTime = 0f;
        } else {
            stateTime += delta;
        }

        // ۳. بررسی تکرارشونده بودن انیمیشن
        boolean isLooping = isAnimationLooping(knight.getActionState());
        TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, isLooping);

        // ۴. فلیپ کردن افقی بر اساس جهت نگاه پلیر
        boolean isFacingLeft = knight.getDirection() == Direction.LEFT;
        if (currentFrame.isFlipX() != isFacingLeft) {
            currentFrame.flip(true, false);
        }

        // ۵. رسم نهایی عکس روی مختصات هیت‌باکس شوالیه
        batch.draw(
            currentFrame,
            knight.getKnightHitBox().x,
            knight.getKnightHitBox().y,
            knight.getKnightHitBox().width,
            knight.getKnightHitBox().height
        );
    }

    private Animation<TextureRegion> getAppropriateAnimation(HollowKnight knight) {
        ActionState action = knight.getActionState();
        MovementState movement = knight.getMovementState();

        // اولویت اول: اکشن‌های حیاتی و مرگبار
        if (action == ActionState.DEAD) return deadAnimation;
        if (action == ActionState.HIT) return hitAnimation;
        if (action == ActionState.DASH) return dashAnimation;

        // اولویت دوم: حالت‌های ترکیبی حمله
        if (action == ActionState.ATTACK) {
            // حمله روی هوا
            if (movement == MovementState.JUMP || movement == MovementState.DOUBLE_JUMP || movement == MovementState.FALL) {
                return airAttackAnimation;
            }
            // حمله در حال دویدن
            if (movement == MovementState.RUN || movement == MovementState.WALK) {
                return runAttackAnimation;
            }
            return attackAnimation; // حمله ایستاده عادی
        }

        // اولویت سوم: انیمیشن‌های حرکتی عادی
        if (movement == MovementState.FALL) return fallAnimation;
        if (movement == MovementState.DOUBLE_JUMP) return doubleJumpAnimation;
        if (movement == MovementState.JUMP) return jumpAnimation;
        if (movement == MovementState.RUN || movement == MovementState.WALK) return runAnimation;

        return idleAnimation;
    }

    private boolean isAnimationLooping(ActionState actionState) {
        return actionState != ActionState.ATTACK &&
            actionState != ActionState.DASH &&
            actionState != ActionState.HIT &&
            actionState != ActionState.DEAD;
    }
}
