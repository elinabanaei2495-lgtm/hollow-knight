package com.workshop.controllers;

import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import com.workshop.services.eventManagers.AchievementManager;
import com.workshop.models.enums.AchievementType;

public class GameController {

    private final Game gameModel;
    private float totalPlayTime = 0f; // تایمر کل بازی

    public GameController(Game gameModel) {
        this.gameModel = gameModel;
    }

    public void update(float delta) {
        // تایمر رو می‌دیم به مدل اصلی بازی تا همه بتونن بخوننش
        gameModel.addPlayTime(delta);

        HollowKnight knight = gameModel.getHollowKnight();

        // این فقط به معنی مرگ شوالیه است
        if (knight.isReadyToEndGame()) {
            System.out.println("GAME OVER! Knight is dead.");
            // اینجا فقط باید منطق ریستارت یا منوی باخت اجرا بشه
            return;
        }

        gameModel.update(delta);
    }

    // =========================================
    // بقیه کدهای ورودی (InputHandler) مثل قبل هستند...
    // =========================================

    private boolean canControlKnight() {
        HollowKnight knight = gameModel.getHollowKnight();
        return knight.getActionState() != ActionState.DEAD &&
            knight.getActionState() != ActionState.HIT &&
            knight.getActionState() != ActionState.DASH;
    }

    public void onMoveRightPressed() {
        if (canControlKnight()) gameModel.getHollowKnight().moveInDirection(Direction.RIGHT);
    }

    public void onMoveLeftPressed() {
        if (canControlKnight()) gameModel.getHollowKnight().moveInDirection(Direction.LEFT);
    }

    public void onJumpPressed() {
        if (canControlKnight()) gameModel.getHollowKnight().initiateJump();
    }

    public void onDashPressed() {
        if (canControlKnight()) gameModel.getHollowKnight().dash();
    }

    public void onAttackPressed() {
        if (canControlKnight()) gameModel.getHollowKnight().attack();
    }

    public void onHorizontalMovementReleased() {
        gameModel.getHollowKnight().stopHorizontalMovement();
    }

    public void onJumpReleased() {
        gameModel.getHollowKnight().stopJump();
    }
}
