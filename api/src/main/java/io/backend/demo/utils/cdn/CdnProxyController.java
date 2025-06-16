package io.backend.demo.utils.cdn;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cdn")
@RequiredArgsConstructor
public class CdnProxyController {

    private final CdnFetchService cdnFetchService;

    @GetMapping("/preview")
    public ResponseEntity<Resource> getMediaPreview(@RequestParam String url) {
        try {
            MediaObject media = cdnFetchService.fetchMedia(url);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(media.getContentType()))
                    .header("X-Media-Type", media.getMediaType()) // e.g., "image" or "video"
                    .body(media.getResource());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .header("X-Error", e.getMessage())
                    .build();
        }
    }
}