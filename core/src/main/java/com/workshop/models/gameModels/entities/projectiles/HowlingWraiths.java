package com.workshop.models.gameModels.entities.projectiles;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;

public class HowlingWraiths extends Projectile {

    private int pulseCount = 0;
    private float lifeTimer = 0f;
    private boolean pulseActive = false;

    public HowlingWraiths(HollowKnight knight) {
        // فراخوانی متد محاسبه مختصات به عنوان اولین دستور
        super(
            calculatePosition(knight),
            0f,
            2,
            true,
            knight.getKnightHitBox().width * 1.5f,
            knight.getKnightHitBox().height * 1.5f
        );
        this.isPiercing = true;
    }

    // 🌟 متد استاتیک برای محاسبه و کالیبره کردن دقیقِ مکانِ جادو
    private static Vector2 calculatePosition(HollowKnight knight) {
        float knightCenterX = knight.getPosition().x + (knight.getKnightHitBox().width / 2f);
        float spellWidth = knight.getKnightHitBox().width * 3f;

        float offsetX = 70f;

        float offsetY = 0f;

        float spellX = (knightCenterX - (spellWidth / 2f)) + offsetX;
        float spellY = knight.getPosition().y + knight.getKnightHitBox().height + offsetY;

        return new Vector2(spellX, spellY);
    }

    @Override
    public void update(float delta) {
        if (!isActive()) return;

        pulseActive = false;
        lifeTimer += delta;

        if (pulseCount == 0 && lifeTimer >= 0.0f) {
            triggerPulse();
        }
        else if (pulseCount == 1 && lifeTimer >= 0.2f) {
            triggerPulse();
        }
        else if (pulseCount == 2 && lifeTimer >= 0.4f) {
            triggerPulse();
        }
        else if (lifeTimer >= 0.6f) {
            this.deactivate();
        }

        getHitbox().setPosition(position.x, position.y);
    }

    private void triggerPulse() {
        pulseActive = true;
        pulseCount++;
    }

    public boolean isPulseActive() {
        return pulseActive;
    }
}
