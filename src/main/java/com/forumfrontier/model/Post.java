package com.forumfrontier.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "posts")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "LONGTEXT", nullable = false)
    private String content;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "author_id", nullable = false)
    @JsonIgnoreProperties({"threads", "posts", "notifications", "password"})
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "thread_id", nullable = false)
    @JsonIgnore
    private Thread thread;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_post_id")
    @JsonIgnore
    private Post parentPost;

    @OneToMany(mappedBy = "parentPost", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"parentPost", "thread"})
    private List<Post> replies = new ArrayList<>();

    @Column(name = "is_accepted_answer")
    private boolean acceptedAnswer = false;

    @Column(name = "like_count")
    private int likeCount = 0;

    @Column(name = "is_edited")
    private boolean edited = false;

    @Column(name = "is_deleted")
    private boolean deleted = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @JsonIgnore
    @ManyToMany
    @JoinTable(
        name = "post_likes",
        joinColumns = @JoinColumn(name = "post_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> likedBy = new ArrayList<>();

    // ── Constructors ──
    public Post() {}

    // ── Getters ──
    public Long getId() { return id; }
    public String getContent() { return content; }
    public User getAuthor() { return author; }
    public Thread getThread() { return thread; }
    public Post getParentPost() { return parentPost; }
    public List<Post> getReplies() { return replies; }
    public boolean isAcceptedAnswer() { return acceptedAnswer; }
    public int getLikeCount() { return likeCount; }
    public boolean isEdited() { return edited; }
    public boolean isDeleted() { return deleted; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<User> getLikedBy() { return likedBy; }

    // ── Setters ──
    public void setId(Long id) { this.id = id; }
    public void setContent(String content) { this.content = content; }
    public void setAuthor(User author) { this.author = author; }
    public void setThread(Thread thread) { this.thread = thread; }
    public void setParentPost(Post parentPost) { this.parentPost = parentPost; }
    public void setReplies(List<Post> replies) { this.replies = replies; }
    public void setAcceptedAnswer(boolean acceptedAnswer) { this.acceptedAnswer = acceptedAnswer; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }
    public void setEdited(boolean edited) { this.edited = edited; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setLikedBy(List<User> likedBy) { this.likedBy = likedBy; }
}
