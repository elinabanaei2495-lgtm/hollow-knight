package com.workshop.services.eventManagers;

import com.workshop.models.enums.EventType;

public interface EventListener {
    void onNotify(EventType eventType, Object data);
}
