package com.logprocessor.entity.bo;

import jakarta.websocket.Session;
import lombok.Getter;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class GroupSession {
    
    private final String groupID;
    private final String groupName;
    private final Set<Session> groupMember;
    
    public GroupSession(String groupName){
        this.groupID = UUID.randomUUID().toString();
        this.groupName = groupName;
        this.groupMember = Collections.newSetFromMap(new ConcurrentHashMap<>());
    }
    
    public void addMember(Session session) {
        groupMember.add(session);
    }
    
    public void removeMember(Session session) {
        groupMember.remove(session);
    }
    
    public void broadcast(String message) {
        groupMember.stream()
                .filter(Session::isOpen)
                .forEach(member -> member.getAsyncRemote().sendText(message));
    }
    
}
