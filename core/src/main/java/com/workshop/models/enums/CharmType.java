package com.workshop.models.enums;

public enum CharmType {
    SOUL_CATCHER("Soul Catcher", "Increases Soul gained from striking enemies.", "assets/Inventory & UI/Charms/Soul Catcher - _0001_charm_more_soul.png"),
    DASHMASTER("Dashmaster", "Allows the bearer to dash more often.", "assets/Inventory & UI/Charms/Dashmaster - _0011_charm_generic_03.png"),
    UNBREAKABLE_STRENGTH("Unbreakable Strength", "Strengthens the bearer, increasing the damage.", "assets/Inventory & UI/Charms/Unbreakable Strength_0002_charm_glass_attack_up_full.png"),
    QUICK_SLASH("Quick Slash", "Allows the bearer to slash much more rapidly.", "assets/Inventory & UI/Charms/Quick Slash - _0003_charm_nail_slash_speed_up.png"),
    QUICK_FOCUS("Quick Focus", "Increases the speed of focusing Soul.", "assets/Inventory & UI/Charms/Quick Focus - _0005_charm_fast_focus.png");

    public final String title;
    public final String description;
    public final String iconPath;

    CharmType(String title, String description, String iconPath) {
        this.title = title;
        this.description = description;
        this.iconPath = iconPath;
    }
}
