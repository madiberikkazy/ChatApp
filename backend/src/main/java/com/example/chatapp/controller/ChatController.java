package com.example.chatapp.controller;

import com.example.chatapp.dto.ChatDTO;
import com.example.chatapp.dto.CreateChatRequest;
import com.example.chatapp.dto.MessageDTO;
import com.example.chatapp.dto.PinRequest;
import com.example.chatapp.service.ChatService;
import com.example.chatapp.service.MessageService;
import com.example.chatapp.service.MessageService.PhotoData;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final ChatService chatService;
    private final MessageService messageService;

    public ChatController(ChatService chatService, MessageService messageService) {
        this.chatService = chatService;
        this.messageService = messageService;
    }

    // ---------- CREATE A CHAT ----------
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ChatDTO> createChat(@RequestBody CreateChatRequest req) {
        return ResponseEntity.ok(
            chatService.createChat(req.getName(), req.getCreatorId(), req.getMemberIds())
        );
    }

    // ---------- LIST USER'S CHATS ----------
    @GetMapping
    public ResponseEntity<List<ChatDTO>> getUserChats(@RequestParam Long userId) {
        return ResponseEntity.ok(chatService.getUserChats(userId));
    }

    // ---------- GET A SINGLE CHAT ----------
    @GetMapping("/{chatId}")
    public ResponseEntity<ChatDTO> getChat(@PathVariable Long chatId) {
        return ResponseEntity.ok(chatService.getChat(chatId));
    }

    // ---------- SEND MESSAGE (text and/or photo) ----------
    @PostMapping(value = "/{chatId}/messages",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MessageDTO> sendMessage(
            @PathVariable Long chatId,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "photo",   required = false) MultipartFile photo,
            @RequestParam("senderId") Long senderId
    ) throws IOException {
        return ResponseEntity.ok(
            messageService.saveMessage(chatId, senderId, content, photo)
        );
    }

    // ---------- LIST MESSAGES ----------
    @GetMapping("/{chatId}/messages")
    public ResponseEntity<List<MessageDTO>> getMessages(@PathVariable Long chatId) {
        return ResponseEntity.ok(messageService.getMessages(chatId));
    }

    // ---------- STREAM A PHOTO (for <img src=...>) ----------
    @GetMapping("/messages/{messageId}/photo")
    public ResponseEntity<byte[]> getPhoto(@PathVariable Long messageId) {
        PhotoData data = messageService.getMessagePhoto(messageId);
        if (data == null) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.parseMediaType(
            data.contentType != null ? data.contentType : "image/jpeg"
        ));
        h.setContentLength(data.bytes.length);
        h.setCacheControl("max-age=3600");
        return new ResponseEntity<>(data.bytes, h, HttpStatus.OK);
    }

    // ---------- SET PIN CODE (THIS IS THE FIX) ----------
    @PostMapping(value = "/{chatId}/pin",
                 consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> setPin(
            @PathVariable Long chatId,
            @RequestBody PinRequest req
    ) {
        chatService.setPinCode(chatId, req.getPinCode());
        return ResponseEntity.ok(Map.of("message", "Pin code set"));
    }

    // ---------- VERIFY PIN ----------
    @PostMapping(value = "/{chatId}/pin/verify",
                 consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Boolean>> verifyPin(
            @PathVariable Long chatId,
            @RequestBody PinRequest req
    ) {
        boolean ok = chatService.verifyPinCode(chatId, req.getPinCode());
        return ResponseEntity.ok(Map.of("valid", ok));
    }

    // ---------- REMOVE PIN ----------
    @DeleteMapping("/{chatId}/pin")
    public ResponseEntity<Map<String, String>> removePin(@PathVariable Long chatId) {
        chatService.removePinCode(chatId);
        return ResponseEntity.ok(Map.of("message", "Pin code removed"));
    }
}
