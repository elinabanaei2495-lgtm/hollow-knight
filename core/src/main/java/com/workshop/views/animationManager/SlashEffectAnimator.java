package com.workshop.views.animationManager;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import com.workshop.views.animationManager.enums.SlashEffectAnimationData;

public class SlashEffectAnimator extends BaseAnimator {

    // هم‌اندازه برد شمشیر روی دشمن‌ها
    private static final float EFFECT_RANGE = 60f;

    private static final float VISUAL_OFFSET = 20f;

    private final Animation<TextureRegion> slashEffect;
    private final Animation<TextureRegion> upSlashEffect;
    private final Animation<TextureRegion> downSlashEffect;

    private float stateTime = 0f;
    private ActionState previousAction = ActionState.NONE;

    public SlashEffectAnimator() {
        slashEffect = createAnimation(SlashEffectAnimationData.SLASH, 0.07f);
        upSlashEffect = createAnimation(SlashEffectAnimationData.UP_SLASH, 0.08f);
        downSlashEffect = createAnimation(SlashEffectAnimationData.DOWN_SLASH, 0.08f);
    }

    public void render(SpriteBatch batch, HollowKnight knight, float delta) {
        ActionState action = knight.getActionState();

        if (!knight.isAttacking()) {
            previousAction = action;
            return;
        }

        // شروع ضربه جدید ← افکت از فریم اول پخش می‌شود
        if (action != previousAction) {
            stateTime = 0f;
            previousAction = action;
        } else {
            stateTime += delta;
        }

        Animation<TextureRegion> effect = getEffectFor(action);
        if (effect.isAnimationFinished(stateTime)) return;

        TextureRegion frame = effect.getKeyFrame(stateTime, false);

        // افکت هم‌جهت با شوالیه می‌چرخد
        boolean isFacingRight = knight.getDirection() == Direction.RIGHT;
        if (frame.isFlipX() != isFacingRight) {
            frame.flip(true, false);
        }

        // گرفتن هیت‌باکس اصلی
        Rectangle effectBox = knight.buildNailHitbox(EFFECT_RANGE);

        // 🌟 ایجاد مختصات جدید فقط برای کشیدن روی صفحه (آفست بصری)
        float drawX = effectBox.x;
        float drawY = effectBox.y;

        // 🌟 کشیدنِ عکسِ افکت به سمت خودِ شوالیه بر اساس جهت ضربه
        if (action == ActionState.ATTACK_UP) {
            drawY -= VISUAL_OFFSET; // هل دادن به پایین (سمت شوالیه)
        }
        else if (action == ActionState.ATTACK_DOWN) {
            drawY += VISUAL_OFFSET; // هل دادن به بالا (سمت شوالیه)
        }
        else {
            // ضربه افقی
            if (isFacingRight) {
                drawX -= VISUAL_OFFSET-35.0f; // هل دادن به چپ (سمت شوالیه)
            } else {
                drawX += VISUAL_OFFSET+35.0f; // هل دادن به راست (سمت شوالیه)
            }
        }

        // رسم فریم در مختصات جدید و آفست‌دار
        batch.draw(frame, drawX, drawY, effectBox.width, effectBox.height);
    }

    private Animation<TextureRegion> getEffectFor(ActionState action) {
        return switch (action) {
            case ATTACK_UP -> upSlashEffect;
            case ATTACK_DOWN -> downSlashEffect;
            default -> slashEffect;
        };
    }
}
