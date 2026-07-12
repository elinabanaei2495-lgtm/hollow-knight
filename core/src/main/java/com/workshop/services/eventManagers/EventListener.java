package com.workshop.services.eventManagers;

import com.workshop.models.enums.EventType;

public interface EventListener {
    //404171155
    void onNotify(EventType eventType, Object data);
}
