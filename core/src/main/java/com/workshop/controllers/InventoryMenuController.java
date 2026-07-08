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

    // پردازش کلیک روی یک چارم
    public void onCharmClicked(CharmType type) {
        if (knight.hasCharm(type)) {
            // اگر قبلاً فعال بود، با کلیک مجدد غیرفعال میشه
            knight.unequipCharm(type);
        } else {
            // اگر غیرفعال بود، تلاش برای فعال‌سازی میکنه
            knight.equipCharm(type);
        }
    }

    // پردازش دکمه بازگشت
    public void onBackClicked() {
        mainGame.changeScreen(ScreenMode.GAME);
    }

    public HollowKnight getKnight() {
        return knight;
    }
}
