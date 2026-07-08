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
        // ۱. بررسی فشرده بودن کلید Ctrl برای تفکیک چیت‌کدها از بازی اصلی
        boolean isCtrlPressed = Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) ||
            Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT);

        if (isCtrlPressed) {
            // ====================================================
            // 🛑 منطقه چیت‌کدها (ارتباط مستقیم با متدهای کنترلر)
            // ====================================================
            if (keycode == Input.Keys.G) {
                gameController.onToggleGodMode();
            }
            else if (keycode == Input.Keys.N) {
                //left
                gameController.onToggleNoclip();
            }
            else if (keycode == Input.Keys.H) {
                gameController.onHealEmergency();
            }
            else if (keycode == Input.Keys.S) {
                gameController.onSoulRefill(); // Ctrl + S برای پر شدن مخزن روح
            }
            else if (keycode == Input.Keys.K) {
                gameController.onKillInsta();
            }
            else if (keycode == Input.Keys.T) {
                gameController.onTeleportToBoss();
            }
        }
        else {
            // ====================================================
            // ⚔️ منطقه بازی اصلی
            // ====================================================
            if (keycode == Input.Keys.RIGHT) {
                gameController.onMoveRightPressed();
            }
            else if (keycode == Input.Keys.LEFT) {
                gameController.onMoveLeftPressed();
            }
            // کلیدهای حرکت عمودی (پرواز در حالت Noclip)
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
                // ضربه جهت‌دار: اگر بالا یا پایین همزمان با X نگه داشته شده باشد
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
                gameController.onFocusPressed(); // دکمه شروع فوکوس
            }
            else if (keycode == Input.Keys.I) {
                gameController.onInventoryPressed();
            }
            else if (keycode == Input.Keys.S) {
                gameController.onCastSpellPressed(); // S خالی برای جادوی افقی
            }
            else if (keycode == Input.Keys.W) {
                gameController.onUpwardSpellPressed(); // جادوی رو به بالا
            }
            else if (keycode == Input.Keys.E) {
                gameController.onInteractPressed(); // شروع گفتگو با زوت
            }
            else if (keycode == Input.Keys.ENTER) {
                gameController.onDialogueAdvancePressed(); // ورق زدن دیالوگ زوت
            }
            else if (keycode == Input.Keys.ESCAPE) {
                gameController.onPauseKeyPressed(); // جادوی رو به بالا
            }

        }

        return true;
    }

    @Override
    public boolean keyUp(int keycode) {
        // مدیریت رها شدن کلیدهای حرکتی افقی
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
            gameController.onFocusReleased(); // دکمه پایان فوکوس
        }
        return true;
    }
}
