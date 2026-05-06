package com.example.chatapp.service;

import com.example.chatapp.dto.ChatDTO;
import com.example.chatapp.dto.UserDTO;
import com.example.chatapp.entity.Chat;
import com.example.chatapp.entity.User;
import com.example.chatapp.exception.ApiException;
import com.example.chatapp.repository.ChatRepository;
import com.example.chatapp.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatRepository chatRepository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public ChatService(ChatRepository chatRepository,
                       UserRepository userRepository,
                       BCryptPasswordEncoder passwordEncoder) {
        this.chatRepository = chatRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ChatDTO createChat(String name, Long creatorId, List<Long> memberIds) {
        if (name == null || name.trim().isEmpty()) {
            throw new ApiException("Chat name is required");
        }
        User creator = userRepository.findById(creatorId)
            .orElseThrow(() -> new ApiException("Creator not found"));

        Set<User> members = new HashSet<>();
        members.add(creator);
        if (memberIds != null) {
            for (Long id : memberIds) {
                userRepository.findById(id).ifPresent(members::add);
            }
        }

        Chat chat = new Chat();
        chat.setName(name.trim());
        chat.setMembers(members);
        chatRepository.save(chat);
        return toDTO(chat);
    }

    @Transactional(readOnly = true)
    public List<ChatDTO> getUserChats(Long userId) {
        return chatRepository.findChatsByUserId(userId).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ChatDTO getChat(Long chatId) {
        Chat chat = chatRepository.findById(chatId)
            .orElseThrow(() -> new ApiException("Chat not found"));
        return toDTO(chat);
    }

    @Transactional
    public void setPinCode(Long chatId, String pinCode) {
        if (pinCode == null || pinCode.length() < 4) {
            throw new ApiException("Pin code must be at least 4 digits");
        }
        Chat chat = chatRepository.findById(chatId)
            .orElseThrow(() -> new ApiException("Chat not found"));
        chat.setPinCode(passwordEncoder.encode(pinCode));
        chatRepository.save(chat);
    }

    @Transactional
    public void removePinCode(Long chatId) {
        Chat chat = chatRepository.findById(chatId)
            .orElseThrow(() -> new ApiException("Chat not found"));
        chat.setPinCode(null);
        chatRepository.save(chat);
    }

    @Transactional(readOnly = true)
    public boolean verifyPinCode(Long chatId, String pinCode) {
        Chat chat = chatRepository.findById(chatId)
            .orElseThrow(() -> new ApiException("Chat not found"));
        if (!chat.hasPin()) return true;
        if (pinCode == null) return false;
        return passwordEncoder.matches(pinCode, chat.getPinCode());
    }

    private ChatDTO toDTO(Chat c) {
        List<UserDTO> memberDTOs = c.getMembers().stream()
            .map(u -> new UserDTO(u.getId(), u.getUsername()))
            .collect(Collectors.toList());
        return new ChatDTO(c.getId(), c.getName(), c.hasPin(), memberDTOs, c.getCreatedAt());
    }
}
