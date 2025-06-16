package io.backend.demo.model.dto.post;

import io.backend.demo.utils.enums.MediaType;
import lombok.Data;

import java.util.List;

@Data
public class PostRequestDto {
    private String title;
    private String content;
    private List<MediaDto> media;

    @Data
    public static class MediaDto {
        private String mediaUrl;
        private MediaType mediaType;
    }
}
