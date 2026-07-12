package com.workshop.views.inputHandlers;

import com.badlogic.gdx.Gdx;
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
        boolean isCtrlPressed = Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) ||
            Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT);

        if (isCtrlPressed) {

            if (keycode == Input.Keys.I) {
                gameController.onToggleGodMode();
            }
            else if (keycode == Input.Keys.W) {
                gameController.onToggleNoclip();
            }
            else if (keycode == Input.Keys.A) {
                gameController.onHealEmergency();
            }
            else if (keycode == Input.Keys.S) {
                gameController.onSoulRefill();
            }
            else if (keycode == Input.Keys.K) {
                gameController.onKillInsta();
            }
            else if (keycode == Input.Keys.T) {
                gameController.onTeleportToBoss();
            }
        }
        else {

            if (keycode == Input.Keys.RIGHT) {
                gameController.onMoveRightPressed();
            }
            else if (keycode == Input.Keys.LEFT) {
                gameController.onMoveLeftPressed();
            }

            else if (keycode == Input.Keys.UP) {
                gameController.onMoveUpPressed();
            }
            else if (keycode == Input.Keys.DOWN) {
                gameController.onMoveDownPressed();
            }
            else if (keycode == Input.Keys.Z) {
                gameController.onJumpPressed();
            }
            else if (keycode == Input.Keys.C) {
                gameController.onDashPressed();
            }
            else if (keycode == Input.Keys.X) {
                if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
                    gameController.onUpAttackPressed();
                }
                else if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
                    gameController.onDownAttackPressed();
                }
                else {
                    gameController.onAttackPressed();
                }
            }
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
            else if (keycode == Input.Keys.E) {
                gameController.onInteractPressed();
            }
            else if (keycode == Input.Keys.ENTER) {
                gameController.onDialogueAdvancePressed();
            }
            else if (keycode == Input.Keys.ESCAPE) {
                gameController.onPauseKeyPressed();
            }

        }

        return true;
    }

    @Override
    public boolean keyUp(int keycode) {

        if (keycode == Input.Keys.RIGHT || keycode == Input.Keys.LEFT) {
            gameController.onHorizontalMovementReleased();
        }
        else if (keycode == Input.Keys.UP || keycode == Input.Keys.DOWN) {
            gameController.onVerticalMovementReleased();
        }
        else if (keycode == Input.Keys.Z) {
            gameController.onJumpReleased();
        }
        else if (keycode == Input.Keys.A) {
            gameController.onFocusReleased();
        }
        return true;
    }
}
