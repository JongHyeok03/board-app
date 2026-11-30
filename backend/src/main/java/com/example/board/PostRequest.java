package com.example.board;

// 글 작성·수정 요청. 수정할 때 author는 무시함
public record PostRequest(String title, String content, String author, String password) {
}
