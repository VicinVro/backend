package io.backend.demo.db.post;

import io.backend.demo.utils.enums.MediaType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MediaFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    private String mediaUrl;    // e.g., /uploads/image1.jpg

    @Enumerated(EnumType.STRING)
    private MediaType mediaType; // TEXT_ONLY, PHOTOS, VIDEO

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;







}
