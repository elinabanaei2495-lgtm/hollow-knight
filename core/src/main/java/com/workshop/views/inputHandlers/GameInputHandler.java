package com.workshop.views.inputHandlers;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter; // استفاده از آداپتور به جای اینترفیس
import com.workshop.controllers.GameController;

// با ارث‌بری از InputAdapter دیگه نیازی به نوشتن متدهای خالیِ موس و تاچ نیست
public class GameInputHandler extends InputAdapter {

    // وابستگی به مدل (HollowKnight) کاملاً حذف شد و کنترلر جایگزینش شد
    private final GameController gameController;

    public GameInputHandler(GameController gameController) {
        this.gameController = gameController;
    }

    @Override
    public boolean keyDown(int keycode) {
        // هندلر فقط رویدادها رو به کنترلر پاس میده
        if (keycode == Input.Keys.RIGHT) {
            gameController.onMoveRightPressed();
        }
        else if (keycode == Input.Keys.LEFT) {
            gameController.onMoveLeftPressed();
        }
        else if (keycode == Input.Keys.Z) {
            gameController.onJumpPressed();
        }
        else if (keycode == Input.Keys.C) {
            gameController.onDashPressed();
        }
        else if (keycode == Input.Keys.X) {
            gameController.onAttackPressed();
        }
        return true;
    }

    @Override
    public boolean keyUp(int keycode) {
        if (keycode == Input.Keys.RIGHT || keycode == Input.Keys.LEFT) {
            gameController.onHorizontalMovementReleased();
        }
        else if (keycode == Input.Keys.Z) {
            gameController.onJumpReleased();
        }
        return true;
    }
}
