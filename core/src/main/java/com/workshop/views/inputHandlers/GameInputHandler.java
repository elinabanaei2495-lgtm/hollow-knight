package com.workshop.views.inputHandlers;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.workshop.controllers.GameController;

public class GameInputHandler extends InputAdapter {

    private final GameController gameController;

    public GameInputHandler(GameController gameController) {
        this.gameController = gameController;
    }

    @Override
    public boolean keyDown(int keycode) {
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
        // 🌟 دکمه شروع فوکوس
        else if (keycode == Input.Keys.A) {
            gameController.onFocusPressed();
        }

        else if (keycode == Input.Keys.I) {
            gameController.onInventoryPressed();
        }

        else if (keycode == Input.Keys.S) {
                gameController.onCastSpellPressed();
        }

        else if (keycode == Input.Keys.W) {
            gameController.onUpwardSpellPressed();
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
        // 🌟 دکمه پایان فوکوس
        else if (keycode == Input.Keys.A) {
            gameController.onFocusReleased();
        }
        return true;
    }
}
