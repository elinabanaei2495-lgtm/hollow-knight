package com.workshop.controllers;

import com.workshop.Main;
import com.workshop.models.enums.CharmType;
import com.workshop.models.enums.ScreenMode;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;

public class InventoryMenuController {

    private final Main mainGame;
    private final HollowKnight knight;

    public InventoryMenuController(Main mainGame) {
        this.mainGame = mainGame;
        this.knight = HollowKnight.getInstance();
    }


    public void onCharmClicked(CharmType type) {
        if (knight.hasCharm(type)) {

            knight.unequipCharm(type);
        } else {

            knight.equipCharm(type);
        }
    }


    public void onBackClicked() {
        mainGame.changeScreen(ScreenMode.GAME);
    }

    public HollowKnight getKnight() {
        return knight;
    }
}
