package com.example.chatapp.service;

import com.example.chatapp.dto.UserDTO;
import com.example.chatapp.entity.User;
import com.example.chatapp.exception.ApiException;
import com.example.chatapp.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDTO register(String username, String password) {
        if (username == null || username.trim().length() < 3) {
            throw new ApiException("Username must be at least 3 characters");
        }
        if (password == null || password.length() < 4) {
            throw new ApiException("Password must be at least 4 characters");
        }
        if (userRepository.existsByUsername(username)) {
            throw new ApiException("Username already taken");
        }
        User u = new User();
        u.setUsername(username.trim());
        u.setPassword(passwordEncoder.encode(password));
        userRepository.save(u);
        return new UserDTO(u.getId(), u.getUsername());
    }

    public UserDTO login(String username, String password) {
        User u = userRepository.findByUsername(username)
            .orElseThrow(() -> new ApiException("Invalid username or password"));
        if (!passwordEncoder.matches(password, u.getPassword())) {
            throw new ApiException("Invalid username or password");
        }
        return new UserDTO(u.getId(), u.getUsername());
    }

    public List<UserDTO> listAll() {
        return userRepository.findAll().stream()
            .map(u -> new UserDTO(u.getId(), u.getUsername()))
            .collect(Collectors.toList());
    }

    public User getById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ApiException("User not found"));
    }
}
