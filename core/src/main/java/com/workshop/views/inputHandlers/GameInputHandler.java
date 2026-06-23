package com.workshop.views.inputHandlers;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.MovementState;

public class GameInputHandler implements InputProcessor {

    private HollowKnight knight;

    public GameInputHandler(HollowKnight knight) {
        this.knight = knight;
    }

    @Override
    public boolean keyDown(int keycode) {
        // وقتی دکمه‌ای فشار داده می‌شود
        if (keycode == Input.Keys.RIGHT) {
            knight.moveInDirection(Direction.RIGHT); // جایگزین setDirection و startMovement
        }
        else if (keycode == Input.Keys.LEFT) {
            knight.moveInDirection(Direction.LEFT); // جایگزین setDirection و startMovement
        }
        else if (keycode == Input.Keys.Z) {
            knight.initiateJump(); // جایگزین startMovement(MovementState.JUMP)
        }
        else if (keycode == Input.Keys.C) {
            knight.dash();
        }
        else if (keycode == Input.Keys.X) {
            knight.attack();
        }
        return true;
    }

    @Override
    public boolean keyUp(int keycode) {
        // وقتی دکمه رها می‌شود
        if (keycode == Input.Keys.RIGHT || keycode == Input.Keys.LEFT) {
            knight.stopHorizontalMovement();
        }
        else if (keycode == Input.Keys.Z) {
            knight.stopJump(); // اضافه شدن منطق پرش کوتاه (Variable Jump Height)
        }
        return true;
    }

    // متدهای زیر برای موس و تایپ هستند که فعلا نیازی به آن‌ها نداریم
    @Override public boolean keyTyped(char character) { return false; }
    @Override public boolean touchDown(int screenX, int screenY, int pointer, int button) { return false; }
    @Override public boolean touchUp(int screenX, int screenY, int pointer, int button) { return false; }
    @Override public boolean touchCancelled(int screenX, int screenY, int pointer, int button) { return false; }
    @Override public boolean touchDragged(int screenX, int screenY, int pointer) { return false; }
    @Override public boolean mouseMoved(int screenX, int screenY) { return false; }
    @Override public boolean scrolled(float amountX, float amountY) { return false; }
}
