package com.example.chatAPP.repository;

import java.util.*;
import java.util.concurrent.*;

import org.springframework.stereotype.Component;

import com.example.chatAPP.Message;

@Component
public class MessageRepository {

    private final Map<String, List<Message>> chatStore = new ConcurrentHashMap<>();

    public void saveMessage(String userId, Message message) {
        chatStore.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>())
                 .add(message);
    }

    public List<Message> findAll() {
        List<Message> allMessages = new ArrayList<>();
        for (List<Message> messages : chatStore.values()) {
            allMessages.addAll(messages);
        }
        return allMessages;
    }

    public List<Message> findLastN(String userId, int n) {
        List<Message> messages = chatStore.getOrDefault(userId, new ArrayList<>());
        int start = Math.max(messages.size() - n, 0);
        return new ArrayList<>(messages.subList(start, messages.size()));
    }
}
