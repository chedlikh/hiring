package com.example.hiring.controllers;

import com.example.hiring.entities.UserProgress;
import com.example.hiring.entities.Users;
import com.example.hiring.repositories.UserRepository;
import com.example.hiring.services.UserProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    @Autowired
    private UserProgressService userProgressService;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/user/{userId}")
    public Map<String, Object> getUserProgress(@PathVariable Integer userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        return userProgressService.getProgressStatus(user);
    }

    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> getCurrentUserProgress() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() instanceof String) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        String email = authentication.getName();
        Users user = userRepository.findByEmail(email);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Authenticated user not found"));
        }

        Map<String, Object> progressStatus = userProgressService.getProgressStatus(user);
        return ResponseEntity.ok(progressStatus);
    }

    @PostMapping("/update/{userId}/{stage}")
    public Map<String, Object> updateUserProgress(@PathVariable Integer userId, @PathVariable String stage) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        UserProgress progress = userProgressService.updateProgress(user, stage);
        return userProgressService.getProgressStatus(user);
    }

    @PostMapping("/reset/{userId}/{stage}")
    public Map<String, Object> resetUserProgress(@PathVariable Integer userId, @PathVariable String stage) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        UserProgress progress = userProgressService.resetProgress(user, stage);
        return userProgressService.getProgressStatus(user);
    }

    @PostMapping("/accept-quiz/{userId}/{postId}")
    public ResponseEntity<Map<String, Object>> acceptUserForQuiz(@PathVariable Integer userId, @PathVariable String postId) {
        try {
            Users user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
            UserProgress progress = userProgressService.acceptUserForQuiz(user, postId);
            return ResponseEntity.ok(userProgressService.getProgressStatus(user));
        } catch (Exception e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }
}