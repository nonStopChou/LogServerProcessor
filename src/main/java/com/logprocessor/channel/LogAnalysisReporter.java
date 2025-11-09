package com.logprocessor.channel;

import com.logprocessor.infra.WebSessionSocketManager;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;


@Slf4j
@ServerEndpoint(value = "/server/log")
@Component
public class LogAnalysisReporter {
    
    private Session session;
    
    private static WebSessionSocketManager webSessionSocketManagerStatic;

    @Autowired
    public void setWebSessionSocketManager(WebSessionSocketManager manager) {
        LogAnalysisReporter.webSessionSocketManagerStatic = manager;
    }

    @OnMessage
    public void onMessage(String message) throws IOException {
        
    }
    
    @OnOpen
    public void onOpen(Session session, EndpointConfig endpointConfig) {
        this.session = session;
        webSessionSocketManagerStatic.addSession(session);
        log.info("New Connection from : {}", session.getId());
    }
    
    @OnClose
    public void onClose(CloseReason closeReason) {
        webSessionSocketManagerStatic.removeSession(session);
        log.info("Session Close for : {} with reason : {}", session.getId(), closeReason);
    }
    
    @OnError
    public void onError(Throwable throwable) throws IOException {
        log.info("Connection Error Session ID : {} with {}", this.session.getId(), throwable.getMessage());
        this.session.close(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, throwable.getMessage()));
    }
}
