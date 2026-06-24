package com.workshop.controllers;

import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;

public class GameController {

    private final Game gameModel;

    // کنترلر حالا فقط مدل رو می‌شناسه و کاملا از ویو بی‌خبره
    public GameController(Game gameModel) {
        this.gameModel = gameModel;
    }

    // این متد فقط و فقط فیزیک و منطق رو آپدیت می‌کنه
    public void update(float delta) {
        HollowKnight knight = gameModel.getHollowKnight();

        if (knight.isReadyToEndGame()) {
            System.out.println("GAME OVER!");
            // اینجا می‌تونی بعداً دستور رفتن به منوی اصلی یا گیم‌اور رو بدی
            return;
        }

        gameModel.update(delta);
    }

    // =========================================
    // دریافت دستورات از InputHandler و چک کردن شرط‌ها
    // =========================================

    private boolean canControlKnight() {
        HollowKnight knight = gameModel.getHollowKnight();
        // چک می‌کنیم شوالیه در وضعیتی باشه که بشه کنترلش کرد
        return knight.getActionState() != ActionState.DEAD &&
            knight.getActionState() != ActionState.HIT &&
            knight.getActionState() != ActionState.DASH;
    }

    public void onMoveRightPressed() {
        if (canControlKnight()) {
            gameModel.getHollowKnight().moveInDirection(Direction.RIGHT);
        }
    }

    public void onMoveLeftPressed() {
        if (canControlKnight()) {
            gameModel.getHollowKnight().moveInDirection(Direction.LEFT);
        }
    }

    public void onJumpPressed() {
        if (canControlKnight()) {
            gameModel.getHollowKnight().initiateJump();
        }
    }

    public void onDashPressed() {
        if (canControlKnight()) {
            gameModel.getHollowKnight().dash();
        }
    }

    public void onAttackPressed() {
        if (canControlKnight()) {
            gameModel.getHollowKnight().attack();
        }
    }

    public void onHorizontalMovementReleased() {
        gameModel.getHollowKnight().stopHorizontalMovement();
    }

    public void onJumpReleased() {
        gameModel.getHollowKnight().stopJump();
    }
}
