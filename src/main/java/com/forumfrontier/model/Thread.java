package com.forumfrontier.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "threads")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Thread {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "LONGTEXT", nullable = false)
    private String content;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "author_id", nullable = false)
    @JsonIgnoreProperties({"threads", "posts", "notifications", "password"})
    private User author;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    @JsonIgnoreProperties({"threads"})
    private Category category;

    @Enumerated(EnumType.STRING)
    private ThreadStatus status = ThreadStatus.OPEN;

    @Enumerated(EnumType.STRING)
    private ThreadType type = ThreadType.DISCUSSION;

    @Column(name = "is_pinned")
    private boolean pinned = false;

    @Column(name = "is_locked")
    private boolean locked = false;

    @Column(name = "view_count")
    private int viewCount = 0;

    @Column(name = "like_count")
    private int likeCount = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(name = "last_reply_at")
    private LocalDateTime lastReplyAt;

    @JsonIgnore
    @OneToMany(mappedBy = "thread", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Post> posts = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "thread_tags", joinColumns = @JoinColumn(name = "thread_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    @JsonIgnore
    @ManyToMany
    @JoinTable(
        name = "thread_likes",
        joinColumns = @JoinColumn(name = "thread_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> likedBy = new ArrayList<>();

    public enum ThreadStatus { OPEN, CLOSED, RESOLVED, ARCHIVED }
    public enum ThreadType   { DISCUSSION, QUESTION, ANNOUNCEMENT, RESOURCE }

    public Thread() {}

    @Transient
    public int getReplyCount() { return posts != null ? posts.size() : 0; }

    // ── Getters ──
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public User getAuthor() { return author; }
    public Category getCategory() { return category; }
    public ThreadStatus getStatus() { return status; }
    public ThreadType getType() { return type; }
    public boolean isPinned() { return pinned; }
    public boolean isLocked() { return locked; }
    public int getViewCount() { return viewCount; }
    public int getLikeCount() { return likeCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getLastReplyAt() { return lastReplyAt; }
    public List<Post> getPosts() { return posts; }
    public List<String> getTags() { return tags; }
    public List<User> getLikedBy() { return likedBy; }

    // ── Setters ──
    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
    public void setAuthor(User author) { this.author = author; }
    public void setCategory(Category category) { this.category = category; }
    public void setStatus(ThreadStatus status) { this.status = status; }
    public void setType(ThreadType type) { this.type = type; }
    public void setPinned(boolean pinned) { this.pinned = pinned; }
    public void setLocked(boolean locked) { this.locked = locked; }
    public void setViewCount(int viewCount) { this.viewCount = viewCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setLastReplyAt(LocalDateTime lastReplyAt) { this.lastReplyAt = lastReplyAt; }
    public void setPosts(List<Post> posts) { this.posts = posts; }
    public void setTags(List<String> tags) { this.tags = tags; }
    public void setLikedBy(List<User> likedBy) { this.likedBy = likedBy; }
}
