package com.forumfrontier.controller;

import com.forumfrontier.model.Resource;
import com.forumfrontier.model.User;
import com.forumfrontier.security.UserDetailsImpl;
import com.forumfrontier.service.ResourceService;
import com.forumfrontier.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    @Autowired private ResourceService resourceService;
    @Autowired private UserService userService;

    @GetMapping
    public ResponseEntity<List<Resource>> getResources() {
        return ResponseEntity.ok(resourceService.getAllApprovedResources());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Resource>> search(@RequestParam String q) {
        return ResponseEntity.ok(resourceService.searchResources(q));
    }

    @PostMapping
    public ResponseEntity<?> createResource(
            @RequestBody Resource resource,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
            Resource saved = resourceService.createResource(resource, user);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMINISTRATOR') or hasRole('EDUCATOR')")
    public ResponseEntity<?> approve(@PathVariable Long id) {
        Resource resource = resourceService.approveResource(id);
        return ResponseEntity.ok(resource);
    }

    @PostMapping("/{id}/download")
    public ResponseEntity<?> download(@PathVariable Long id) {
        Resource resource = resourceService.incrementDownload(id);
        return ResponseEntity.ok(Map.of("fileUrl", resource.getFileUrl(), "downloadCount", resource.getDownloadCount()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        resourceService.deleteResource(id);
        return ResponseEntity.ok(Map.of("message", "Resource deleted"));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public ResponseEntity<List<Resource>> getAllResources() {
        return ResponseEntity.ok(resourceService.getAllResources());
    }
}
