package com.logprocessor.infra;


import com.logprocessor.entity.bo.SessionSender;
import jakarta.websocket.Session;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;


@Slf4j
@Component
public class WebSessionSocketManager {

    private final ConcurrentHashMap<String, SessionSender> SESSIONS = new ConcurrentHashMap<>();
    
    public void addSession(Session session) {
        SESSIONS.put(session.getId(), new SessionSender(session));
        log.info("Add Session : {}", session.getId());
    }
    
    public void removeSession(Session session) {
        SESSIONS.remove(session.getId());
        log.info("Remove Session : {}", session.getId());
    }
    
    public void broadcast(String message) {
        SESSIONS.values().stream().filter(SessionSender::isOpen)
                        .forEach(sessionSender -> sessionSender.send(message));
    }
    
}
