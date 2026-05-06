package com.example.chatapp.dto;

import java.time.LocalDateTime;

public class MessageDTO {
    private Long id;
    private String content;
    private boolean hasPhoto;
    private Long senderId;
    private String senderName;
    private LocalDateTime createdAt;

    public MessageDTO() {}

    public MessageDTO(Long id, String content, boolean hasPhoto,
                      Long senderId, String senderName, LocalDateTime createdAt) {
        this.id = id;
        this.content = content;
        this.hasPhoto = hasPhoto;
        this.senderId = senderId;
        this.senderName = senderName;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public boolean isHasPhoto() { return hasPhoto; }
    public void setHasPhoto(boolean hasPhoto) { this.hasPhoto = hasPhoto; }
    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
