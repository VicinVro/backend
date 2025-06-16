package io.backend.demo.repository.post;

import io.backend.demo.db.post.MediaFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaFileRepository extends JpaRepository<MediaFile, Long> {
}
