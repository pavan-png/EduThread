package com.forumfrontier.dto;

import jakarta.validation.constraints.NotBlank;

public class PostRequest {

    @NotBlank
    private String content;

    private Long parentPostId;

    public PostRequest() {}

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Long getParentPostId() { return parentPostId; }
    public void setParentPostId(Long parentPostId) { this.parentPostId = parentPostId; }
}
