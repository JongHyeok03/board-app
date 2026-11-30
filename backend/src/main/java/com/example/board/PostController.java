package com.example.board;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public PostController(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    // 목록 조회 (본문 제외, 최신순)
    @GetMapping
    public List<PostSummary> list() {
        return postRepository.findAllByOrderByIdDesc().stream()
                .map(PostSummary::from)
                .toList();
    }

    // 상세 조회
    @GetMapping("/{id}")
    public Post get(@PathVariable Long id) {
        return find(id);
    }

    // 작성: 비밀번호는 암호화해서 저장
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Post create(@RequestBody PostRequest request) {
        validateContent(request);
        validatePassword(request.password());
        String author = isBlank(request.author()) ? "익명" : request.author().trim();
        if (author.length() > 50) {
            throw badRequest("작성자는 50자 이하로 입력하세요.");
        }
        Post post = new Post(request.title().trim(), request.content(), author,
                passwordEncoder.encode(request.password()));
        return postRepository.save(post);
    }

    // 비밀번호 확인 (수정 화면으로 들어가기 전에 사용)
    @PostMapping("/{id}/verify")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verify(@PathVariable Long id, @RequestBody PasswordRequest request) {
        checkPassword(find(id), request.password());
    }

    // 수정: 비밀번호가 맞을 때만
    @PutMapping("/{id}")
    @Transactional
    public Post update(@PathVariable Long id, @RequestBody PostRequest request) {
        validateContent(request);
        Post post = find(id);
        checkPassword(post, request.password());
        post.update(request.title().trim(), request.content());
        return post;
    }

    // 삭제: 비밀번호가 맞을 때만
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @RequestBody(required = false) PasswordRequest request) {
        Post post = find(id);
        checkPassword(post, request == null ? null : request.password());
        postRepository.delete(post);
    }

    private Post find(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "게시글이 없습니다: " + id));
    }

    private void checkPassword(Post post, String rawPassword) {
        boolean ok = !isBlank(rawPassword)
                && post.getPasswordHash() != null
                && passwordEncoder.matches(rawPassword, post.getPasswordHash());
        if (!ok) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "비밀번호가 일치하지 않습니다.");
        }
    }

    private void validateContent(PostRequest request) {
        if (request == null || isBlank(request.title()) || isBlank(request.content())) {
            throw badRequest("제목과 내용은 필수입니다.");
        }
        if (request.title().trim().length() > 200) {
            throw badRequest("제목은 200자 이하로 입력하세요.");
        }
    }

    private void validatePassword(String password) {
        if (isBlank(password) || password.length() < 4 || password.length() > 30) {
            throw badRequest("비밀번호는 4~30자로 입력하세요.");
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
