package com.forumfrontier.controller;

import com.forumfrontier.model.User;
import com.forumfrontier.repository.PostRepository;
import com.forumfrontier.repository.ThreadRepository;
import com.forumfrontier.repository.UserRepository;
import com.forumfrontier.service.CategoryService;
import com.forumfrontier.service.ResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class AdminController {

    @Autowired private UserRepository userRepository;
    @Autowired private ThreadRepository threadRepository;
    @Autowired private PostRepository postRepository;
    @Autowired private CategoryService categoryService;
    @Autowired private ResourceService resourceService;

    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalThreads = threadRepository.count();
        long totalPosts = postRepository.count();
        long totalCategories = categoryService.getAllCategories().size();
        long studentCount = userRepository.countByRole(User.Role.STUDENT);
        long educatorCount = userRepository.countByRole(User.Role.EDUCATOR);
        long adminCount = userRepository.countByRole(User.Role.ADMINISTRATOR);
        long pendingResources = resourceService.getAllResources().stream()
            .filter(r -> !r.isApproved()).count();

        return ResponseEntity.ok(Map.of(
            "totalUsers", totalUsers,
            "totalThreads", totalThreads,
            "totalPosts", totalPosts,
            "totalCategories", totalCategories,
            "studentCount", studentCount,
            "educatorCount", educatorCount,
            "adminCount", adminCount,
            "pendingResources", pendingResources
        ));
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @GetMapping("/threads")
    public ResponseEntity<?> getAllThreads() {
        return ResponseEntity.ok(threadRepository.findAll());
    }

    @GetMapping("/resources/pending")
    public ResponseEntity<?> getPendingResources() {
        return ResponseEntity.ok(
            resourceService.getAllResources().stream()
                .filter(r -> !r.isApproved()).toList()
        );
    }
}
