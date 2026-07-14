package com.example.chatAPP.controller;

import com.example.chatAPP.Message;
import com.example.chatAPP.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageRestController {

    @Autowired
    private ChatService chatService;

    @GetMapping
    public List<Message> getMessages() {
        return chatService.getAllMessages();
    }
}
