package com.workshop.models.gameModels.entities.livings.zote;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.enums.EventType;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.services.eventManagers.EventManager;

public class Zote extends Entity {

    private static final float WIDTH = 90f;
    private static final float HEIGHT = 150f;

    private final Rectangle hitBox;
    private ZoteState state = ZoteState.IDLE;
    private int currentLineIndex = 0;

    public Zote(Vector2 position) {
        super(position);
        this.hitBox = new Rectangle(position.x, position.y, WIDTH, HEIGHT);
    }

    // شروع گفتگو: زوت وارد استیت TALK می‌شود و متن خط فعلی از طریق EventManager برای ویو فرستاده می‌شود
    public void startConversation() {
        if (state == ZoteState.TALK) return;

        state = ZoteState.TALK;
        currentLineIndex = 0;
        notifyCurrentLine();
    }

    // ورق خوردن دیالوگ با Enter؛ بعد از آخرین خط گفتگو تمام و زوت دوباره IDLE می‌شود
    public void advanceConversation() {
        if (state != ZoteState.TALK) return;

        currentLineIndex++;
        if (currentLineIndex >= ZoteDialogue.values().length) {
            endConversation();
        } else {
            notifyCurrentLine();
        }
    }

    private void endConversation() {
        state = ZoteState.IDLE;
        EventManager.getInstance().notify(EventType.ZOTE_DIALOGUE_ENDED, null);
    }

    private void notifyCurrentLine() {
        EventManager.getInstance().notify(
            EventType.ZOTE_DIALOGUE_LINE_CHANGED,
            ZoteDialogue.values()[currentLineIndex].getText()
        );
    }

    public boolean isInConversation() { return state == ZoteState.TALK; }
    public ZoteState getState() { return state; }
    public Rectangle getHitBox() { return hitBox; }
}
