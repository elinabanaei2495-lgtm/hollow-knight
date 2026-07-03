package com.workshop.services.eventManagers;

import com.workshop.models.enums.EventType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventManager {
    private static EventManager instance;
    private Map<EventType, List<EventListener>> listeners = new HashMap<>();

    private EventManager() {
        for (EventType type : EventType.values()) {
            listeners.put(type, new ArrayList<>());
        }
    }

    public static EventManager getInstance() {
        if (instance == null) {
            instance = new EventManager();
        }
        return instance;
    }

    public void addListener(EventType eventType, EventListener listener) {
        listeners.get(eventType).add(listener);
    }

    public void notify(EventType eventType, Object data) {
        for (EventListener listener : listeners.get(eventType)) {
            listener.onNotify(eventType, data);
        }
    }
}
