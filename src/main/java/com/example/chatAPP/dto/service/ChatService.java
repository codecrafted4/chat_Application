package com.example.chatAPP.service;

import com.example.chatAPP.Message;
import com.example.chatAPP.repository.MessageRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    private final MessageRepository repository;
    private final AIService aiService;

    public ChatService(MessageRepository repository, AIService aiService) {
        this.repository = repository;
        this.aiService = aiService;
    }

    public List<Message> saveMessage(String userId, Message message) {

        // 1. Set metadata
        message.setTimestamp(LocalDateTime.now());

        // 2. Save user message
        repository.saveMessage(userId, message);

        // 3. Check AI trigger
        if (isAiTriggered(message.getContent())) {
            

            // 4. Get chat history
            
            List<Message> history = repository.findLastN(userId, 10);

            // 5. Generate AI response
            String aiResponse = aiService.generateResponse(history);

            // 6. Create AI message
            Message aiMsg = new Message();
            aiMsg.setSender("AI");
            aiMsg.setContent(aiResponse);
            aiMsg.setTimestamp(LocalDateTime.now());

            // 7. Save AI message
            repository.saveMessage(userId, aiMsg);
            

            return List.of(message, aiMsg);
        }

        return List.of(message);
    }
    public List<Message> getAllMessages() {
        return repository.findAll();
    }

    private boolean isAiTriggered(String content) {
        return content != null && content.toLowerCase().contains("hey ai");
    }
}

