package com.workshop.models.gameModels.worlds;
import com.badlogic.gdx.math.Rectangle;

public class SolidBlock {
    private final Rectangle bounds;
    private final boolean isDeadly;

    public SolidBlock(float x, float y, float width, float height, boolean isDeadly) {
        this.bounds = new Rectangle(x, y, width, height);
        this.isDeadly = isDeadly;
    }

    public Rectangle getBounds() { return bounds; }
    public boolean isDeadly() { return isDeadly; }
}
