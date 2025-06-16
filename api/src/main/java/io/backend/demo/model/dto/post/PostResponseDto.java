package io.backend.demo.model.dto.post;

import io.backend.demo.utils.enums.MediaType;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class PostResponseDto {
    private UUID id;
    private String title;
    private String content;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String authorUsername;
    private List<MediaDto> media;

    @Data
    public static class MediaDto {
        private String mediaUrl;
        private MediaType mediaType;
    }
}
