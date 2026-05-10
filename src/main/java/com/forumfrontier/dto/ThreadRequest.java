package com.forumfrontier.dto;

import com.forumfrontier.model.Thread;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class ThreadRequest {

    @NotBlank
    @Size(min = 5, max = 255)
    private String title;

    @NotBlank
    private String content;

    @NotNull
    private Long categoryId;

    private Thread.ThreadType type = Thread.ThreadType.DISCUSSION;

    private List<String> tags;

    public ThreadRequest() {}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public Thread.ThreadType getType() { return type; }
    public void setType(Thread.ThreadType type) { this.type = type; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
}
