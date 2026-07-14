package com.example.chatAPP.controller;

import java.security.Principal;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import com.example.chatAPP.Message;
import com.example.chatAPP.dto.ChatRequest;
import com.example.chatAPP.service.ChatService;
import java.util.List;

@Controller
public class ChatController {
    @Autowired
    private ChatService chatService;
    

    @MessageMapping("/chat")
    @SendTo("/topic/messages")
    public List<Message> sendMessage(Message message, Principal principal) {

        String userId = (principal != null) ? principal.getName() : "anonymous";

        return chatService.saveMessage(userId, message);
    }
    
}
