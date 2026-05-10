package com.forumfrontier.controller;

import com.forumfrontier.dto.PostRequest;
import com.forumfrontier.dto.ThreadRequest;
import com.forumfrontier.model.Post;
import com.forumfrontier.model.Thread;
import com.forumfrontier.model.User;
import com.forumfrontier.security.UserDetailsImpl;
import com.forumfrontier.service.PostService;
import com.forumfrontier.service.ThreadService;
import com.forumfrontier.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/threads")
public class ThreadController {

    @Autowired private ThreadService threadService;
    @Autowired private PostService postService;
    @Autowired private UserService userService;

    @GetMapping
    public ResponseEntity<Page<Thread>> getAllThreads(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(threadService.getAllThreads(page, size));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<Thread>> getByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(threadService.getThreadsByCategory(categoryId, page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<Thread>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(threadService.searchThreads(q, page, size));
    }

    @GetMapping("/trending")
    public ResponseEntity<List<Thread>> getTrending() {
        return ResponseEntity.ok(threadService.getTrendingThreads());
    }

    @GetMapping("/recent")
    public ResponseEntity<List<Thread>> getRecent() {
        return ResponseEntity.ok(threadService.getRecentThreads());
    }

    @GetMapping("/pinned")
    public ResponseEntity<List<Thread>> getPinned() {
        return ResponseEntity.ok(threadService.getPinnedThreads());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getThread(@PathVariable Long id) {
        return threadService.getThreadById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createThread(
            @Valid @RequestBody ThreadRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
            Thread thread = threadService.createThread(request, user);
            return ResponseEntity.ok(thread);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateThread(
            @PathVariable Long id,
            @Valid @RequestBody ThreadRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
            Thread thread = threadService.updateThread(id, request, user);
            return ResponseEntity.ok(thread);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteThread(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            threadService.deleteThread(id);
            return ResponseEntity.ok(Map.of("message", "Thread deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<?> toggleLike(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"));
        Thread thread = threadService.toggleLike(id, user);
        return ResponseEntity.ok(Map.of("likeCount", thread.getLikeCount()));
    }

    @PostMapping("/{id}/pin")
    @PreAuthorize("hasRole('ADMINISTRATOR') or hasRole('EDUCATOR')")
    public ResponseEntity<?> togglePin(@PathVariable Long id) {
        Thread thread = threadService.togglePin(id);
        return ResponseEntity.ok(Map.of("pinned", thread.isPinned()));
    }

    @PostMapping("/{id}/lock")
    @PreAuthorize("hasRole('ADMINISTRATOR') or hasRole('EDUCATOR')")
    public ResponseEntity<?> toggleLock(@PathVariable Long id) {
        Thread thread = threadService.toggleLock(id);
        return ResponseEntity.ok(Map.of("locked", thread.isLocked()));
    }

    // Posts within a thread
    @GetMapping("/{threadId}/posts")
    public ResponseEntity<List<Post>> getPosts(@PathVariable Long threadId) {
        return ResponseEntity.ok(postService.getPostsByThread(threadId));
    }

    @PostMapping("/{threadId}/posts")
    public ResponseEntity<?> createPost(
            @PathVariable Long threadId,
            @Valid @RequestBody PostRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
            Post post = postService.createPost(threadId, request, user);
            return ResponseEntity.ok(post);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/posts/{postId}/like")
    public ResponseEntity<?> likePost(
            @PathVariable Long postId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"));
        Post post = postService.toggleLike(postId, user);
        return ResponseEntity.ok(Map.of("likeCount", post.getLikeCount()));
    }

    @PostMapping("/posts/{postId}/accept")
    public ResponseEntity<?> acceptAnswer(
            @PathVariable Long postId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"));
        Post post = postService.markAsAnswer(postId, user);
        return ResponseEntity.ok(Map.of("accepted", post.isAcceptedAnswer()));
    }

    @PutMapping("/posts/{postId}")
    public ResponseEntity<?> updatePost(
            @PathVariable Long postId,
            @Valid @RequestBody PostRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
            Post post = postService.updatePost(postId, request, user);
            return ResponseEntity.ok(post);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/posts/{postId}")
    public ResponseEntity<?> deletePost(
            @PathVariable Long postId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
            postService.deletePost(postId, user);
            return ResponseEntity.ok(Map.of("message", "Post deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
