package io.backend.demo.model.dto.location;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserLocationUpdatesDTO {
    private UUID userId;
    private double latitude;
    private double longitude;
    private double radius;
    private LocalDateTime lastUpdated;
}
