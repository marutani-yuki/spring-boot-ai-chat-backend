package com.example.aichatbackend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.aichatbackend.entity.ChatMessage;
import com.example.aichatbackend.entity.User;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage>  findAllByUserOrderByCreatedAtAscIdAsc(User user);
    void deleteByUser(User user);
    void deleteAllByUser(User user);
}
