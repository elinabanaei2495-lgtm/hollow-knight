package com.workshop.models.gameModels.entities.livings.zote;

public enum ZoteDialogue {

    LINE_ONE("Behold, for I am the illustrious Zote the Mighty, a warrior of unmatched legend! Incur my wrath, and your doom is assured."),
    LINE_TWO("Countless adversaries have met their bitter end upon the edge of my nail, Life Ender. I warn you, do not tempt my ire."),
    LINE_THREE("Out of my sight! If you seek to test your pitiful mettle, go cross blades with the False Knight!");

    private final String text;

    ZoteDialogue(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }
}
