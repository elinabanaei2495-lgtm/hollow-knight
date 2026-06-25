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

        attackAnimation = createAnimation(KnightAnimationData.ATTACK, 0.1f);
        runAttackAnimation = createAnimation(KnightAnimationData.RUN_ATTACK, 0.1f);
        airAttackAnimation = createAnimation(KnightAnimationData.AIR_ATTACK, 0.1f);

        dashAnimation = createAnimation(KnightAnimationData.DASH, 0.08f);
        hitAnimation = createAnimation(KnightAnimationData.HIT, 0.1f);
        deadAnimation = createAnimation(KnightAnimationData.DEAD, 0.15f);

        currentAnimation = idleAnimation;
    }

    public void render(SpriteBatch batch, HollowKnight knight, float delta) {
        Animation<TextureRegion> nextAnimation = getAppropriateAnimation(knight);

        if (nextAnimation != currentAnimation) {
            currentAnimation = nextAnimation;
            stateTime = 0f;
        } else {
            stateTime += delta;
        }

        boolean isLooping = isAnimationLooping(knight);
        TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, isLooping);

        boolean isFacingRight = knight.getDirection() == Direction.RIGHT;
        if (currentFrame.isFlipX() != isFacingRight) {
            currentFrame.flip(true, false);
        }

        // ==========================================
        // جادوی تغییر سایز (Scale) و تنظیم مرکز (Offset)
        // ==========================================

        // ۱. ضریب بزرگ‌نمایی عکس (با این عدد بازی کن تا به سایز دلخواه برسی، مثلا 2.5f یا 3.0f)
        float scale = 1.4f;

        float hitBoxX = knight.getKnightHitBox().x;
        float hitBoxY = knight.getKnightHitBox().y;
        float hitBoxWidth = knight.getKnightHitBox().width;
        float hitBoxHeight = knight.getKnightHitBox().height;

        // ۲. ابعاد جدیدی که قرار است روی مانیتور نقاشی شود
        float drawWidth = hitBoxWidth * scale;
        float drawHeight = hitBoxHeight * scale;

        float drawX = hitBoxX - (drawWidth - hitBoxWidth) / 2f;

        float drawY = hitBoxY;

        batch.draw(
            currentFrame,
            drawX,
            drawY,
            drawWidth,
            drawHeight
        );
        // ۵. رسم نهایی عکسِ بزرگ‌شده با مختصات جدید
        batch.draw(
            currentFrame,
            drawX,
            drawY,
            drawWidth,
            drawHeight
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

    // ورودی متد رو تغییر دادیم تا کل آبجکت شوالیه رو بگیره
    private boolean isAnimationLooping(HollowKnight knight) {
        ActionState action = knight.getActionState();
        MovementState movement = knight.getMovementState();

        // ۱. اکشن‌هایی که نباید تکرار بشن (حمله، دمیج، مرگ، دش)
        if (action == ActionState.ATTACK ||
            action == ActionState.DASH ||
            action == ActionState.HIT ||
            action == ActionState.DEAD) {
            return false;
        }

        // ۲. حرکت‌هایی که نباید تکرار بشن (پرش و سقوط)
        // وقتی انیمیشن پرش تموم بشه، روی فریم آخر فریز میشه تا زمانی که جاذبه کاراکتر رو پایین بکشه
        if (movement == MovementState.JUMP ||
            movement == MovementState.DOUBLE_JUMP ||
            movement == MovementState.FALL) {
            return false;
        }

        // ۳. بقیه موارد (مثل راه رفتن و ایستادن) باید مدام تکرار بشن
        return true;
    }
}
