package io.backend.demo.controller.post;

import io.backend.demo.model.dto.post.PostRequestDto;
import io.backend.demo.model.dto.post.PostResponseDto;
import io.backend.demo.service.post.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // Accepts multipart/form-data with JSON and file
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponseDto> createPost(
            @RequestPart("post") @Valid PostRequestDto postRequestDto,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestHeader("X-User-Id") UUID authorId
    ) {
        PostResponseDto createdPost = postService.createPost(postRequestDto, file, authorId);
        return ResponseEntity.ok(createdPost);
    }

    @GetMapping
    public ResponseEntity<List<PostResponseDto>> getAllPosts() {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponseDto> getPost(@PathVariable UUID id) {
        return ResponseEntity.ok(postService.getPostById(id));
    }
}
