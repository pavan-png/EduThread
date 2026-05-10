package com.forumfrontier.service;

import com.forumfrontier.dto.PostRequest;
import com.forumfrontier.model.Post;
import com.forumfrontier.model.Thread;
import com.forumfrontier.model.User;
import com.forumfrontier.repository.PostRepository;
import com.forumfrontier.repository.ThreadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PostService {

    @Autowired private PostRepository postRepository;
    @Autowired private ThreadRepository threadRepository;
    @Autowired private NotificationService notificationService;
    @Autowired private UserService userService;

    @Transactional
    public Post createPost(Long threadId, PostRequest request, User author) {
        Thread thread = threadRepository.findById(threadId)
            .orElseThrow(() -> new RuntimeException("Thread not found"));

        if (thread.isLocked()) {
            throw new RuntimeException("Thread is locked");
        }

        Post post = new Post();
        post.setContent(request.getContent());
        post.setAuthor(author);
        post.setThread(thread);

        if (request.getParentPostId() != null) {
            Post parentPost = postRepository.findById(request.getParentPostId())
                .orElseThrow(() -> new RuntimeException("Parent post not found"));
            post.setParentPost(parentPost);
        }

        thread.setLastReplyAt(LocalDateTime.now());
        threadRepository.save(thread);

        Post saved = postRepository.save(post);
        userService.addReputation(author, 2);
        notificationService.notifyNewReply(saved);
        return saved;
    }

    public List<Post> getPostsByThread(Long threadId) {
        Thread thread = threadRepository.findById(threadId)
            .orElseThrow(() -> new RuntimeException("Thread not found"));
        return postRepository.findByThreadAndParentPostIsNullOrderByCreatedAtAsc(thread);
    }

    @Transactional
    public Post toggleLike(Long postId, User user) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));

        if (post.getLikedBy().contains(user)) {
            post.getLikedBy().remove(user);
            post.setLikeCount(post.getLikeCount() - 1);
        } else {
            post.getLikedBy().add(user);
            post.setLikeCount(post.getLikeCount() + 1);
            userService.addReputation(post.getAuthor(), 1);
            notificationService.notifyPostLiked(post, user);
        }
        return postRepository.save(post);
    }

    @Transactional
    public Post markAsAnswer(Long postId, User currentUser) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));

        Thread thread = post.getThread();
        if (!thread.getAuthor().getId().equals(currentUser.getId()) &&
            currentUser.getRole() != User.Role.ADMINISTRATOR &&
            currentUser.getRole() != User.Role.EDUCATOR) {
            throw new RuntimeException("Unauthorized");
        }

        // Unmark previous accepted answers
        List<Post> threadPosts = postRepository.findByThreadAndParentPostIsNullOrderByCreatedAtAsc(thread);
        threadPosts.forEach(p -> {
            if (p.isAcceptedAnswer()) {
                p.setAcceptedAnswer(false);
                postRepository.save(p);
            }
        });

        post.setAcceptedAnswer(!post.isAcceptedAnswer());
        if (post.isAcceptedAnswer()) {
            userService.addReputation(post.getAuthor(), 15);
            thread.setStatus(Thread.ThreadStatus.RESOLVED);
            threadRepository.save(thread);
            notificationService.notifyAnswerAccepted(post);
        }
        return postRepository.save(post);
    }

    @Transactional
    public Post updatePost(Long postId, PostRequest request, User currentUser) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));

        if (!post.getAuthor().getId().equals(currentUser.getId()) &&
            currentUser.getRole() != User.Role.ADMINISTRATOR) {
            throw new RuntimeException("Unauthorized");
        }

        post.setContent(request.getContent());
        post.setEdited(true);
        post.setUpdatedAt(LocalDateTime.now());
        return postRepository.save(post);
    }

    @Transactional
    public void deletePost(Long postId, User currentUser) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));

        if (!post.getAuthor().getId().equals(currentUser.getId()) &&
            currentUser.getRole() != User.Role.ADMINISTRATOR) {
            throw new RuntimeException("Unauthorized");
        }

        post.setDeleted(true);
        post.setContent("[This post has been deleted]");
        postRepository.save(post);
    }
}
