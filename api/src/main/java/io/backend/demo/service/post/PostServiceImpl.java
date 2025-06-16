package io.backend.demo.service.post;

import io.backend.demo.db.auth.UserAuth;
import io.backend.demo.db.post.MediaFile;
import io.backend.demo.db.post.Post;
import io.backend.demo.model.dto.post.PostRequestDto;
import io.backend.demo.model.dto.post.PostResponseDto;
import io.backend.demo.repository.auth.UserAuthRepository;
import io.backend.demo.repository.post.PostRepository;
import io.backend.demo.utils.enums.MediaType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserAuthRepository userAuthRepository;

    @Value("${upload.folder:uploads/}")
    private String uploadFolder;

    @Override
    public PostResponseDto createPost(PostRequestDto requestDto, MultipartFile file, UUID authorId) {
        UserAuth author = userAuthRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("Author not found"));

        Post post = new Post();
        post.setTitle(requestDto.getTitle());
        post.setContent(requestDto.getContent());
        post.setAuthor(author);

        // Save file and build MediaFile list
        if (file != null && !file.isEmpty()) {
            try {
                String savedUrl = saveFile(file);
                MediaFile mediaFile = new MediaFile();
                mediaFile.setMediaUrl(savedUrl);
                mediaFile.setMediaType(resolveMediaType(file.getContentType()));

                mediaFile.setPost(post);

                post.setMediaFiles(List.of(mediaFile));
            } catch (IOException e) {
                throw new RuntimeException("Failed to save uploaded file", e);
            }
        } else {
            post.setMediaFiles(List.of()); // optional: empty list
        }

        Post saved = postRepository.save(post);
        return mapToDto(saved);
    }

    private String saveFile(MultipartFile file) throws IOException {
        File uploadDir = new File(uploadFolder);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(uploadFolder, filename);
        Files.write(filePath, file.getBytes());

        return "/uploads/" + filename; // This should be exposed by static file mapping
    }

    @Override
    public List<PostResponseDto> getAllPosts() {
        return postRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public PostResponseDto getPostById(UUID id) {
        return postRepository.findById(id).map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Post not found"));
    }

    private PostResponseDto mapToDto(Post post) {
        PostResponseDto dto = new PostResponseDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());
        dto.setAuthorUsername(post.getAuthor().getUsername());

        List<PostResponseDto.MediaDto> mediaDtos = post.getMediaFiles().stream()
                .map(media -> {
                    PostResponseDto.MediaDto md = new PostResponseDto.MediaDto();
                    md.setMediaUrl(media.getMediaUrl());
                    md.setMediaType(media.getMediaType());
                    return md;
                }).collect(Collectors.toList());

        dto.setMedia(mediaDtos);
        return dto;
    }
    private MediaType resolveMediaType(String contentType) {
        if (contentType == null) return MediaType.TEXT_ONLY;

        if (contentType.startsWith("image/")) {
            return MediaType.PHOTOS;
        } else if (contentType.startsWith("video/")) {
            return MediaType.VIDEO;
        } else {
            return MediaType.TEXT_ONLY;
        }
    }

}
