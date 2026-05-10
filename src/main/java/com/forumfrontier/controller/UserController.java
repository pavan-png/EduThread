package com.forumfrontier.controller;

import com.forumfrontier.dto.UserDTO;
import com.forumfrontier.model.User;
import com.forumfrontier.security.UserDetailsImpl;
import com.forumfrontier.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired private UserService userService;

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return userService.findByUsername(userDetails.getUsername())
            .map(user -> ResponseEntity.ok(UserDTO.fromUser(user)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        return userService.findById(id)
            .map(user -> ResponseEntity.ok(UserDTO.fromUser(user)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<User>> getLeaderboard() {
        return ResponseEntity.ok(userService.getTopUsers());
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(
            @RequestBody UserDTO dto,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userService.updateProfile(userDetails.getId(), dto);
            return ResponseEntity.ok(UserDTO.fromUser(user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/me/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody Map<String, String> payload,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            userService.changePassword(
                userDetails.getId(),
                payload.get("oldPassword"),
                payload.get("newPassword")
            );
            return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping("/{id}/toggle-active")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<?> toggleActive(@PathVariable Long id) {
        User user = userService.toggleUserActive(id);
        return ResponseEntity.ok(Map.of("active", user.isActive()));
    }

    @PostMapping("/{id}/change-role")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<?> changeRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload) {
        try {
            User.Role role = User.Role.valueOf(payload.get("role").toUpperCase());
            User user = userService.changeRole(id, role);
            return ResponseEntity.ok(UserDTO.fromUser(user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
