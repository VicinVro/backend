package io.backend.demo.utils.cdn;

import lombok.Getter;
import org.springframework.core.io.ByteArrayResource;

@Getter
public class MediaObject {
    private final ByteArrayResource resource;
    private final String mediaType;     // "image" or "video"
    private final String contentType;   // e.g., "image/png" or "video/mp4"

    public MediaObject(ByteArrayResource resource, String mediaType, String contentType) {
        this.resource = resource;
        this.mediaType = mediaType;
        this.contentType = contentType;
    }

}
