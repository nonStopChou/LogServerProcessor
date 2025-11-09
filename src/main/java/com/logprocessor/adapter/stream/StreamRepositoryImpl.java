package com.logprocessor.adapter.stream;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.logprocessor.infra.WebSessionSocketManager;
import com.logprocessor.usecase.log.port.out.StreamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class StreamRepositoryImpl implements StreamRepository {

    private final WebSessionSocketManager webSessionSocketManager;
    private static final ObjectMapper objectMapper = new ObjectMapper();


    @Override
    public void broadcastToAll(String message) {
        log.info("broadcast message : {}", message);
        webSessionSocketManager.broadcast(message);
    }

    @Override
    public void broadcastToAll(Object obj) throws JsonProcessingException {
        String jsonStr = objectMapper.writeValueAsString(obj);
        log.info("broadcast message : {}", jsonStr);
        webSessionSocketManager.broadcast(jsonStr);
    }

}
