package com.forumfrontier.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sender_id")
    @JsonIgnoreProperties({"threads", "posts", "notifications", "password"})
    private User sender;

    @Column(name = "sender_name")
    private String senderName;

    @Column(name = "room_id")
    private String roomId;

    @Enumerated(EnumType.STRING)
    private MessageType type = MessageType.CHAT;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum MessageType { CHAT, JOIN, LEAVE, SYSTEM }

    public ChatMessage() {}

    // ── Getters ──
    public Long getId() { return id; }
    public String getContent() { return content; }
    public User getSender() { return sender; }
    public String getSenderName() { return senderName; }
    public String getRoomId() { return roomId; }
    public MessageType getType() { return type; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // ── Setters ──
    public void setId(Long id) { this.id = id; }
    public void setContent(String content) { this.content = content; }
    public void setSender(User sender) { this.sender = sender; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public void setType(MessageType type) { this.type = type; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
