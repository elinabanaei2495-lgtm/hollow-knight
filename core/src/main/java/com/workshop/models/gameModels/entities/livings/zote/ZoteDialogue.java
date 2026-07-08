package com.workshop.models.gameModels.entities.livings.zote;

// متن دیالوگ‌های زوت به ترتیب نمایش
public enum ZoteDialogue {

    LINE_ONE("I am Zote the Mighty, a knight of great renown. Cross me, and you shall know regret."),
    LINE_TWO("I have felled hundreds of foes with my nail, Life Ender. Do not test my patience."),
    LINE_THREE("Now begone! A knight of my calibre has no time for wandering vagabonds.");

    private final String text;

    ZoteDialogue(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }
}
