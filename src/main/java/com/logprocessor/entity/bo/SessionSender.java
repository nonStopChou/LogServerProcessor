package com.logprocessor.entity.bo;

import jakarta.websocket.Session;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@Slf4j
public class SessionSender {
    
    private final Session session;
    private final BlockingQueue<String> messageQueue = new LinkedBlockingQueue<>();
    private final Thread senderThread;
    
    public SessionSender(Session session) {
        this.session = session;
        this.senderThread = new Thread(this::runSender);
        this.senderThread.start();
    }
    
    public void send(String message) {
        if(session.isOpen()) {
            this.messageQueue.offer(message);
        }else {
            log.info("Session is close...");
        }
    }
    
    public void runSender() {
        while (session.isOpen() || !messageQueue.isEmpty()) {
            try {
                String message = messageQueue.poll(500, TimeUnit.MILLISECONDS);
                if(message != null && session.isOpen()){
                    session.getBasicRemote().sendText(message);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("SenderThread interrupt.");
            } catch (IOException e) {
                log.warn("Sending Message Exception Occurred.");
            }

        }
    }
    
    public void close() {
        this.senderThread.interrupt();
    }
    
    public boolean isOpen() {
        return this.session.isOpen();
    }
    
    
    
}
