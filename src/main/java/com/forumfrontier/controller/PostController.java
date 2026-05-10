package com.forumfrontier.controller;

import com.forumfrontier.dto.PostRequest;
import com.forumfrontier.model.Post;
import com.forumfrontier.model.User;
import com.forumfrontier.repository.UserRepository;
import com.forumfrontier.security.UserDetailsImpl;
import com.forumfrontier.service.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired private PostService postService;
    @Autowired private UserRepository userRepository;

    @GetMapping("/thread/{threadId}")
    public ResponseEntity<List<Post>> getPostsByThread(@PathVariable Long threadId) {
        return ResponseEntity.ok(postService.getPostsByThread(threadId));
    }

    @PostMapping("/thread/{threadId}")
    public ResponseEntity<?> createPost(
            @PathVariable Long threadId,
            @Valid @RequestBody PostRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userRepository.findById(userDetails.getId()).orElseThrow();
            Post post = postService.createPost(threadId, request, user);
            return ResponseEntity.ok(post);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody PostRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userRepository.findById(userDetails.getId()).orElseThrow();
            Post post = postService.updatePost(id, request, user);
            return ResponseEntity.ok(post);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePost(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userRepository.findById(userDetails.getId()).orElseThrow();
            postService.deletePost(id, user);
            return ResponseEntity.ok(Map.of("message", "Post deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<?> toggleLike(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userRepository.findById(userDetails.getId()).orElseThrow();
            Post post = postService.toggleLike(id, user);
            return ResponseEntity.ok(Map.of("likeCount", post.getLikeCount()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<?> markAsAnswer(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userRepository.findById(userDetails.getId()).orElseThrow();
            Post post = postService.markAsAnswer(id, user);
            return ResponseEntity.ok(Map.of("accepted", post.isAcceptedAnswer()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
