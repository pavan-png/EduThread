package com.forumfrontier.controller;

import com.forumfrontier.model.ChatMessage;
import com.forumfrontier.model.User;
import com.forumfrontier.repository.ChatMessageRepository;
import com.forumfrontier.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
public class ChatController {

    @Autowired private SimpMessagingTemplate messagingTemplate;
    @Autowired private ChatMessageRepository chatMessageRepository;
    @Autowired private UserService userService;

    @MessageMapping("/chat/{roomId}/send")
    public void sendMessage(
            @DestinationVariable String roomId,
            @Payload ChatMessage chatMessage,
            Principal principal) {
        if (principal != null) {
            chatMessage.setSenderName(principal.getName());
            userService.findByUsername(principal.getName())
                .ifPresent(chatMessage::setSender);
        }
        chatMessage.setRoomId(roomId);
        chatMessage.setType(ChatMessage.MessageType.CHAT);
        chatMessageRepository.save(chatMessage);
        messagingTemplate.convertAndSend("/topic/chat/" + roomId, chatMessage);
    }

    @MessageMapping("/chat/{roomId}/join")
    public void joinRoom(
            @DestinationVariable String roomId,
            @Payload ChatMessage chatMessage,
            Principal principal) {
        if (principal != null) chatMessage.setSenderName(principal.getName());
        chatMessage.setType(ChatMessage.MessageType.JOIN);
        chatMessage.setContent(chatMessage.getSenderName() + " joined the room");
        chatMessage.setRoomId(roomId);
        messagingTemplate.convertAndSend("/topic/chat/" + roomId, chatMessage);
    }

    @MessageMapping("/chat/{roomId}/leave")
    public void leaveRoom(
            @DestinationVariable String roomId,
            @Payload ChatMessage chatMessage,
            Principal principal) {
        if (principal != null) chatMessage.setSenderName(principal.getName());
        chatMessage.setType(ChatMessage.MessageType.LEAVE);
        chatMessage.setContent(chatMessage.getSenderName() + " left the room");
        chatMessage.setRoomId(roomId);
        messagingTemplate.convertAndSend("/topic/chat/" + roomId, chatMessage);
    }

    @GetMapping("/api/chat/{roomId}/history")
    public ResponseEntity<List<ChatMessage>> getChatHistory(@PathVariable String roomId) {
        List<ChatMessage> messages = chatMessageRepository.findTop50ByRoomIdOrderByCreatedAtDesc(roomId);
        return ResponseEntity.ok(messages);
    }
}
