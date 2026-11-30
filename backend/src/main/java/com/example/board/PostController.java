package com.example.board;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostRepository postRepository;

    public PostController(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    // 목록 조회
    @GetMapping
    public List<Post> list() {
        return postRepository.findAllByOrderByIdDesc();
    }

    // 단건 조회
    @GetMapping("/{id}")
    public Post get(@PathVariable Long id) {
        return find(id);
    }

    // 작성
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Post create(@RequestBody PostRequest request) {
        validate(request);
        String author = isBlank(request.author()) ? "익명" : request.author().trim();
        return postRepository.save(new Post(request.title().trim(), request.content(), author));
    }

    // 수정
    @PutMapping("/{id}")
    @Transactional
    public Post update(@PathVariable Long id, @RequestBody PostRequest request) {
        validate(request);
        Post post = find(id);
        post.update(request.title().trim(), request.content());
        return post;
    }

    // 삭제
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        postRepository.delete(find(id));
    }

    private Post find(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글이 없습니다: " + id));
    }

    private void validate(PostRequest request) {
        if (request == null || isBlank(request.title()) || isBlank(request.content())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "제목과 내용은 필수입니다.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
