package com.example.chatapp.service;

import com.example.chatapp.dto.MessageDTO;
import com.example.chatapp.entity.Chat;
import com.example.chatapp.entity.Message;
import com.example.chatapp.entity.User;
import com.example.chatapp.exception.ApiException;
import com.example.chatapp.repository.ChatRepository;
import com.example.chatapp.repository.MessageRepository;
import com.example.chatapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;
    private final UserRepository userRepository;

    public MessageService(MessageRepository messageRepository,
                          ChatRepository chatRepository,
                          UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.chatRepository = chatRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public MessageDTO saveMessage(Long chatId, Long senderId,
                                  String content, MultipartFile photo) throws IOException {
        Chat chat = chatRepository.findById(chatId)
            .orElseThrow(() -> new ApiException("Chat not found"));
        User sender = userRepository.findById(senderId)
            .orElseThrow(() -> new ApiException("User not found"));

        boolean noText = content == null || content.trim().isEmpty();
        boolean noPhoto = photo == null || photo.isEmpty();
        if (noText && noPhoto) {
            throw new ApiException("Message must have text or a photo");
        }

        Message msg = new Message();
        msg.setChat(chat);
        msg.setSender(sender);
        msg.setContent(noText ? null : content.trim());

        if (!noPhoto) {
            String type = photo.getContentType();
            if (type == null || !type.startsWith("image/")) {
                throw new ApiException("Only image files are allowed");
            }
            msg.setPhoto(photo.getBytes());
            msg.setPhotoContentType(type);
            msg.setPhotoName(photo.getOriginalFilename());
        }

        messageRepository.save(msg);
        return toDTO(msg);
    }

    @Transactional(readOnly = true)
    public List<MessageDTO> getMessages(Long chatId) {
        return messageRepository.findByChatIdOrderByCreatedAtAsc(chatId).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PhotoData getMessagePhoto(Long messageId) {
        Message m = messageRepository.findById(messageId).orElse(null);
        if (m == null || !m.hasPhoto()) return null;
        // Force the lazy bytes to load inside the transaction
        return new PhotoData(m.getPhoto(), m.getPhotoContentType());
    }

    public static class PhotoData {
        public final byte[] bytes;
        public final String contentType;
        public PhotoData(byte[] bytes, String contentType) {
            this.bytes = bytes;
            this.contentType = contentType;
        }
    }

    private MessageDTO toDTO(Message m) {
        return new MessageDTO(
            m.getId(),
            m.getContent(),
            m.hasPhoto(),
            m.getSender().getId(),
            m.getSender().getUsername(),
            m.getCreatedAt()
        );
    }
}
