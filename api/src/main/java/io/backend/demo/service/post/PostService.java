package io.backend.demo.service.post;

import io.backend.demo.model.dto.post.PostRequestDto;
import io.backend.demo.model.dto.post.PostResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface PostService {
    PostResponseDto createPost(PostRequestDto requestDto, MultipartFile file, UUID authorId);
    List<PostResponseDto> getAllPosts();
    PostResponseDto getPostById(UUID id);
}
