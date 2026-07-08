package com.workshop.models.gameModels.entities.livings.zote;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.enums.EventType;
import com.workshop.models.gameModels.entities.Entity;
import com.workshop.services.eventManagers.EventManager;

/**
 * زوت توانا!
 * طبق سه مورد اول توضیحات، فقط دو رفتار دارد: ایستادن (Idle) و گفتگو با هالونایت.
 * هر خط دیالوگ با سیستم Observer (دقیقا مثل اعلان دستاوردها) به View و AudioManager خبر داده می‌شود
 * تا مدل هیچ وابستگی‌ای به نمایش و صدا نداشته باشد.
 */
public class Zote extends Entity {

    private static final float WIDTH = 180f;
    private static final float HEIGHT = 300f;

    private static final String[] DIALOGUE_LINES = {
        "I am Zote the Mighty, a knight of great renown. Cross me, and you shall know regret.",
        "I have felled hundreds of foes with my nail, Life Ender. Do not test my patience.",
        "Now begone! A knight of my calibre has no time for wandering vagabonds."
    };

    private final Rectangle hitBox;
    private boolean inConversation = false;
    private int currentLineIndex = 0;

    public Zote(Vector2 position) {
        super(position);
        this.hitBox = new Rectangle(position.x, position.y, WIDTH, HEIGHT);
    }

    /** شروع گفتگو: توقف بازیکن را کنترلر انجام می‌دهد؛ اینجا فقط خط اول اعلان می‌شود */
    public void startConversation() {
        if (inConversation) return;

        inConversation = true;
        currentLineIndex = 0;
        notifyCurrentLine();
    }

    /** ورق خوردن دیالوگ با Enter؛ بعد از خط سوم گفتگو تمام می‌شود */
    public void advanceConversation() {
        if (!inConversation) return;

        currentLineIndex++;
        if (currentLineIndex >= DIALOGUE_LINES.length) {
            endConversation();
        } else {
            notifyCurrentLine();
        }
    }

    private void endConversation() {
        inConversation = false;
        EventManager.getInstance().notify(EventType.ZOTE_DIALOGUE_ENDED, null);
    }

    private void notifyCurrentLine() {
        EventManager.getInstance().notify(EventType.ZOTE_DIALOGUE_LINE_CHANGED, DIALOGUE_LINES[currentLineIndex]);
    }

    public boolean isInConversation() { return inConversation; }
    public Rectangle getHitBox() { return hitBox; }
}
