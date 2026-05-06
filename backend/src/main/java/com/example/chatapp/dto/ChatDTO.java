package com.example.chatapp.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ChatDTO {
    private Long id;
    private String name;
    private boolean hasPin;
    private List<UserDTO> members;
    private LocalDateTime createdAt;

    public ChatDTO() {}

    public ChatDTO(Long id, String name, boolean hasPin, List<UserDTO> members, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.hasPin = hasPin;
        this.members = members;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isHasPin() { return hasPin; }
    public void setHasPin(boolean hasPin) { this.hasPin = hasPin; }
    public List<UserDTO> getMembers() { return members; }
    public void setMembers(List<UserDTO> members) { this.members = members; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
