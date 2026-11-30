package com.example.board;

import java.time.LocalDateTime;

// 목록 화면용 응답 (본문 제외)
public record PostSummary(Long id, String title, String author, LocalDateTime createdAt) {

    public static PostSummary from(Post post) {
        return new PostSummary(post.getId(), post.getTitle(), post.getAuthor(), post.getCreatedAt());
    }
}
