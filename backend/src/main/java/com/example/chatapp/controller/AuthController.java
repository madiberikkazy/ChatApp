package com.example.chatapp.controller;

import com.example.chatapp.dto.AuthRequest;
import com.example.chatapp.dto.UserDTO;
import com.example.chatapp.service.UserService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDTO> register(@RequestBody AuthRequest req) {
        return ResponseEntity.ok(userService.register(req.getUsername(), req.getPassword()));
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserDTO> login(@RequestBody AuthRequest req) {
        return ResponseEntity.ok(userService.login(req.getUsername(), req.getPassword()));
    }
}
