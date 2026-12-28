package com.example.aichatbackend.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.aichatbackend.dto.ChatMessageSendRequest;
import com.example.aichatbackend.dto.GuestMessageResponse;
import com.example.aichatbackend.service.ChatMessageService;

@RestController
@RequestMapping("/api/guest/message")
public class GuestChatController {
    
    public final ChatMessageService chatMessageService;

    public GuestChatController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    @PostMapping
    public GuestMessageResponse reply(@RequestBody ChatMessageSendRequest request) {
        return chatMessageService.replyGuestMessage(request);
    }
}
