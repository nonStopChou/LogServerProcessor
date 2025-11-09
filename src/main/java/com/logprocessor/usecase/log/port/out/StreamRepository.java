package com.logprocessor.usecase.log.port.out;

import com.fasterxml.jackson.core.JsonProcessingException;

public interface StreamRepository {
    
    void broadcastToAll(String message);
    
    void broadcastToAll(Object obj) throws JsonProcessingException;
}
