package io.backend.demo.model.dto.location;

import io.backend.demo.utils.enums.profile.LocationSharingMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationSettingsDTO {
    private Double proximityRadiusMeters;
    private Boolean locationSharingEnabled;
    private LocationSharingMode locationSharingMode;
}