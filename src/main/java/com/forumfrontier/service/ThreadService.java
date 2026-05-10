package com.forumfrontier.service;

import com.forumfrontier.dto.ThreadRequest;
import com.forumfrontier.model.Category;
import com.forumfrontier.model.Thread;
import com.forumfrontier.model.User;
import com.forumfrontier.repository.CategoryRepository;
import com.forumfrontier.repository.ThreadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ThreadService {

    @Autowired private ThreadRepository threadRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private NotificationService notificationService;

    @Transactional
    public Thread createThread(ThreadRequest request, User author) {
        Category category = categoryRepository.findById(request.getCategoryId())
            .orElseThrow(() -> new RuntimeException("Category not found"));

        Thread thread = new Thread();
        thread.setTitle(request.getTitle());
        thread.setContent(request.getContent());
        thread.setAuthor(author);
        thread.setCategory(category);
        thread.setType(request.getType());
        if (request.getTags() != null) {
            thread.setTags(request.getTags());
        }

        Thread saved = threadRepository.save(thread);
        notificationService.notifyNewThread(saved);
        return saved;
    }

    public Page<Thread> getAllThreads(int page, int size) {
        return threadRepository.findAllByOrderByPinnedDescCreatedAtDesc(
            PageRequest.of(page, size));
    }

    public Page<Thread> getThreadsByCategory(Long categoryId, int page, int size) {
        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new RuntimeException("Category not found"));
        return threadRepository.findByCategoryOrderByPinnedDescCreatedAtDesc(
            category, PageRequest.of(page, size));
    }

    public Optional<Thread> getThreadById(Long id) {
        threadRepository.incrementViewCount(id);
        return threadRepository.findById(id);
    }

    public Page<Thread> searchThreads(String query, int page, int size) {
        return threadRepository.searchThreads(query, PageRequest.of(page, size));
    }

    public List<Thread> getPinnedThreads() {
        return threadRepository.findByPinnedTrue();
    }

    public List<Thread> getTrendingThreads() {
        return threadRepository.findTop5ByOrderByViewCountDesc();
    }

    public List<Thread> getRecentThreads() {
        return threadRepository.findTop5ByOrderByCreatedAtDesc();
    }

    @Transactional
    public Thread toggleLike(Long threadId, User user) {
        Thread thread = threadRepository.findById(threadId)
            .orElseThrow(() -> new RuntimeException("Thread not found"));

        if (thread.getLikedBy().contains(user)) {
            thread.getLikedBy().remove(user);
            thread.setLikeCount(thread.getLikeCount() - 1);
        } else {
            thread.getLikedBy().add(user);
            thread.setLikeCount(thread.getLikeCount() + 1);
            notificationService.notifyThreadLiked(thread, user);
        }
        return threadRepository.save(thread);
    }

    @Transactional
    public Thread togglePin(Long threadId) {
        Thread thread = threadRepository.findById(threadId)
            .orElseThrow(() -> new RuntimeException("Thread not found"));
        thread.setPinned(!thread.isPinned());
        return threadRepository.save(thread);
    }

    @Transactional
    public Thread toggleLock(Long threadId) {
        Thread thread = threadRepository.findById(threadId)
            .orElseThrow(() -> new RuntimeException("Thread not found"));
        thread.setLocked(!thread.isLocked());
        return threadRepository.save(thread);
    }

    @Transactional
    public void deleteThread(Long threadId) {
        threadRepository.deleteById(threadId);
    }

    @Transactional
    public Thread updateThread(Long threadId, ThreadRequest request, User currentUser) {
        Thread thread = threadRepository.findById(threadId)
            .orElseThrow(() -> new RuntimeException("Thread not found"));

        if (!thread.getAuthor().getId().equals(currentUser.getId()) &&
            currentUser.getRole() != User.Role.ADMINISTRATOR) {
            throw new RuntimeException("Unauthorized");
        }

        thread.setTitle(request.getTitle());
        thread.setContent(request.getContent());
        thread.setUpdatedAt(LocalDateTime.now());
        if (request.getTags() != null) thread.setTags(request.getTags());
        return threadRepository.save(thread);
    }
}
