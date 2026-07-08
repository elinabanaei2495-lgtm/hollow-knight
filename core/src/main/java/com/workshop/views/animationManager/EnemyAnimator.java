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

    // نقشه‌ای که می‌گوید برای هر EnemyState چه انیمیشنی باید پخش شود
    private final Map<EnemyState, Animation<TextureRegion>> animations;

    private Animation<TextureRegion> currentAnimation;
    private float stateTime = 0f;

    // کانستراکتورِ هوشمند: دیتاهای هر دشمن از بیرون به این کلاس تزریق می‌شود
    public EnemyAnimator(Map<EnemyState, AnimationMetaData> enemyDataMap, float frameDuration) {
        animations = new EnumMap<>(EnemyState.class);

        // لود کردن تمام انیمیشن‌هایی که برای این دشمن خاص به ما پاس داده شده
        for (Map.Entry<EnemyState, AnimationMetaData> entry : enemyDataMap.entrySet()) {
            animations.put(entry.getKey(), createAnimation(entry.getValue(), frameDuration));
        }

        // یک مقدار پیش‌فرض برای جلوگیری از ارور NullPointer
       // currentAnimation = animations.get(EnemyState.NORMAL_MOVING);
    }

    public void render(SpriteBatch batch, Enemy enemy, float delta) {
         float scale=1.4f;
        // ۱. دریافت استیتِ فعلی از منطقِ دشمن
        EnemyState currentState = enemy.getState();

        Animation<TextureRegion> nextAnimation = animations.get(currentState);

        // اگر انیمیشنی برای یک استیت خاص تعریف نشده بود، انیمیشن عادی رو پخش کن
        if (nextAnimation == null) {
            nextAnimation = animations.get(EnemyState.NORMAL_MOVING);
        }

        // ۲. آپدیت تایمر انیمیشن
        if (nextAnimation != currentAnimation) {
            currentAnimation = nextAnimation;
            stateTime = 0f;
        } else {
            stateTime += delta;
        }

        // ۳. منطق تکرار (Looping) بر اساس EnemyState دقیقِ خودت
        boolean isLooping = isAnimationLooping(currentState);
        TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, isLooping);

        // ۴. چرخاندن عکس بر اساس جهت حرکت
        // فرض می‌کنیم متد getDirection() یا isFacingLeft() در مدل دشمن وجود دارد
        boolean isFacingRight = enemy.isFacingRight();
        if (currentFrame.isFlipX() != isFacingRight) {
            currentFrame.flip(true, false);
        }

        // ۵. جادوی مقیاس‌دهی و هم‌تراز کردن کف پا (تکنیک Bottom Alignment)
        float hitBoxX = enemy.getEnemyHitBox().x;
        float hitBoxY = enemy.getEnemyHitBox().y;
        float hitBoxWidth = enemy.getEnemyHitBox().width;
        float hitBoxHeight = enemy.getEnemyHitBox().height;

        float drawWidth = hitBoxWidth * scale;
        float drawHeight = hitBoxHeight * scale;

        // شیفت در محور X برای تقارن، و چسباندن محور Y به کف هیت‌باکس
        float drawX = hitBoxX - (drawWidth - hitBoxWidth) / 2f;
        float drawY = hitBoxY;

        // ۶. رسم نهایی
        // هنگام چشمک زدن بعد از ضربه خوردن، بعضی فریم‌ها رسم نمی‌شوند
        if (enemy.isHitFlashVisible()) {
            batch.draw(currentFrame, drawX, drawY, drawWidth, drawHeight);
        }
    }

    // متد کمکی برای تعیین اینکه کدام استیت‌ها فقط یک بار پخش می‌شوند
    private boolean isAnimationLooping(EnemyState state) {
        if (state == EnemyState.DEAD ||
            state == EnemyState.HIT ||
            state == EnemyState.ATTACKING) {
            return false;
        }
        // استیت‌های NORMAL_MOVING و MOVING_TOWARD_KNIGHT باید مدام تکرار بشن
        return true;
    }
}
