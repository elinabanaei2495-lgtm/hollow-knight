package com.workshop.controllers;

import com.badlogic.gdx.math.Vector2;
import com.workshop.Main;
import com.workshop.models.enums.EventType;
import com.workshop.models.enums.ScreenMode;
import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enums.Direction;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.livings.zote.Zote;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import com.workshop.models.gameModels.entities.projectiles.HowlingWraiths;
import com.workshop.models.gameModels.entities.projectiles.VengefulSpirit;
import com.workshop.services.eventManagers.EventManager;

public class GameController {

    private final Game gameModel;
    private final Main mainGame;
    private boolean victorySequenceStarted = false;
    private float victoryTimer = 0f;
    private float requiredVictoryTime = 4.0f;

    public GameController(Game gameModel, Main mainGame) {
        this.gameModel = gameModel;
        this.mainGame = mainGame;
    }

    public void update(float delta) {
        gameModel.addPlayTime(delta);

        HollowKnight knight = gameModel.getHollowKnight();

        if (knight.isReadyToEndGame()) {
            gameModel.respawn();
            gameModel.incrementDeathCount();
            return;
        }


        if (gameModel.isGameWon()) {

            if (!victorySequenceStarted) {
                victorySequenceStarted = true;
                knight.getVelocity().set(0, 0);
                knight.stopHorizontalMovement();

                if (gameModel.getTotalPlayTime() <= 240f) {
                    requiredVictoryTime = 7.5f;
                } else {
                    requiredVictoryTime = 4.0f;
                }
            }


            victoryTimer += delta;


            if (victoryTimer >= requiredVictoryTime) {
                victorySequenceStarted = false;
                victoryTimer = 0f;
                mainGame.changeScreen(ScreenMode.VICTORY_MENU);
            }
            return;
        }

        gameModel.update(delta);
    }


    private boolean canControlKnight() {
        HollowKnight knight = gameModel.getHollowKnight();
        return knight.getActionState() != ActionState.DEAD &&
            knight.getKnockbackTimer() <= 0f &&
            knight.getActionState() != ActionState.DASH &&
            knight.getActionState() != ActionState.FOCUS &&
            knight.getActionState() != ActionState.CAST_SPELL &&
            !isTalkingToZote();
    }

    public void onMoveRightPressed() { if (canControlKnight()) gameModel.getHollowKnight().moveInDirection(Direction.RIGHT); }
    public void onMoveLeftPressed() { if (canControlKnight()) gameModel.getHollowKnight().moveInDirection(Direction.LEFT); }
    public void onJumpPressed() { if (canControlKnight()) gameModel.getHollowKnight().initiateJump(); }
    public void onDashPressed() { if (canControlKnight()) gameModel.getHollowKnight().dash(); }
    public void onAttackPressed() { if (canControlKnight()) gameModel.getHollowKnight().attack(); }
    public void onUpAttackPressed() { if (canControlKnight()) gameModel.getHollowKnight().attackUp(); }
    public void onDownAttackPressed() { if (canControlKnight()) gameModel.getHollowKnight().attackDown(); }
    public void onHorizontalMovementReleased() { gameModel.getHollowKnight().stopHorizontalMovement(); }
    public void onJumpReleased() { gameModel.getHollowKnight().stopJump(); }

    public void onFocusPressed() {
        HollowKnight knight = gameModel.getHollowKnight();
        if (canControlKnight()) knight.startFocus();
        else if (knight.getActionState() == ActionState.FOCUS) knight.setFocusButtonHeld(true);
    }

    public void onFocusReleased() { gameModel.getHollowKnight().setFocusButtonHeld(false); }
    public void onInventoryPressed() {
        if (canControlKnight()) {
            gameModel.getHollowKnight().stopHorizontalMovement();
            mainGame.changeScreen(ScreenMode.INVENTORY_MENU);
        }
    }

    public void onCastSpellPressed() {
        HollowKnight knight = gameModel.getHollowKnight();
        if (canControlKnight()) {
            if (knight.castSpell()) {
                float spawnX = (knight.getDirection() == Direction.RIGHT) ?
                    knight.getPosition().x + 80 : knight.getPosition().x - 80;
                float spawnY = knight.getPosition().y + 40;
                VengefulSpirit spirit = new VengefulSpirit(new Vector2(spawnX, spawnY), knight.getDirection());
                gameModel.getCurrRoom().getActiveProjectiles().add(spirit);
            }
        }
    }

    public void onUpwardSpellPressed() {
        HollowKnight knight = gameModel.getHollowKnight();
        if (canControlKnight()) {
            if (knight.castUpwardSpell()) {
                HowlingWraiths wraiths = new HowlingWraiths(knight);
                gameModel.getCurrRoom().getActiveProjectiles().add(wraiths);
            }
        }
    }

    public void onMoveUpPressed() { if (canControlKnight() && Game.getInstance().isNoclip()) gameModel.getHollowKnight().flyUp(); }
    public void onMoveDownPressed() { if (canControlKnight() && Game.getInstance().isNoclip()) gameModel.getHollowKnight().flyDown(); }
    public void onVerticalMovementReleased() { if (Game.getInstance().isNoclip()) gameModel.getHollowKnight().stopVerticalFlight(); }

    public void onToggleGodMode() { Game.getInstance().setGodMode(!Game.getInstance().isGodMode()); }
    public void onToggleNoclip() {
        boolean noclipEnabled = !Game.getInstance().isNoclip();
        Game.getInstance().setNoclip(noclipEnabled);
        if (!noclipEnabled) gameModel.getHollowKnight().stopVerticalFlight();
    }
    public void onHealEmergency() { if (canControlKnight()) Game.getInstance().setEmergencyHealArmed(true); }
    public void onSoulRefill() {
        if (canControlKnight()) {
            HollowKnight knight = gameModel.getHollowKnight();
            knight.addSoul(knight.getMaxSoul());
        }
    }

    public void onKillInsta() {
        if (gameModel != null && gameModel.getCurrRoom() != null) {
            for (Enemy enemy : gameModel.getCurrRoom().getActiveEnemies()) {
                enemy.takeDamage(100);
            }
        }
    }

    public void onTeleportToBoss() {
        if (gameModel != null) {
            gameModel.transitionToDifferentWorld("Crossroads", "roomTwo", "door_d");
        }
    }

    public void onInteractPressed() {
        Zote zote = getZoteInCurrentRoom();
        if (zote == null || zote.isInConversation()) return;
        if (canControlKnight() && gameModel.getCurrRoom().isKnightAtZoteMeetingZone()) {
            gameModel.getHollowKnight().stopHorizontalMovement();
            zote.startConversation();
        }
    }

    public void onDialogueAdvancePressed() {
        Zote zote = getZoteInCurrentRoom();
        if (zote != null && zote.isInConversation()) zote.advanceConversation();
    }

    private Zote getZoteInCurrentRoom() {
        return (gameModel.getCurrRoom() != null) ? gameModel.getCurrRoom().getZote() : null;
    }

    private boolean isTalkingToZote() {
        Zote zote = getZoteInCurrentRoom();
        return zote != null && zote.isInConversation();
    }

    public void onPauseKeyPressed() {
        EventManager.getInstance().notify(EventType.WORLD_CHANGED, "MainMenu");
        mainGame.changeScreen(ScreenMode.PAUSE_MENU);
    }
}
