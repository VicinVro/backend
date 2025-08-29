package io.backend.demo.controller.location;

import io.backend.demo.db.profile.UserProfile;
import io.backend.demo.model.api_response.ApiResponseDTO;
import io.backend.demo.model.dto.location.LocationSettingsDTO;
import io.backend.demo.model.error.CustomException;
import io.backend.demo.repository.profile.UserProfileRepository;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import io.backend.demo.utils.enums.profile.LocationSharingMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/location/settings")
public class LocationSettingsController {

    @Autowired
    private UserProfileRepository userProfileRepository;

    @GetMapping
    public ResponseEntity<ApiResponseDTO<LocationSettingsDTO>> getLocationSettings(Authentication auth) {
        try {
            UUID userId = UUID.fromString(auth.getName());
            UserProfile userProfile = userProfileRepository.findById(userId)
                    .orElseThrow(() -> new CustomException("User profile not found", ApplicationErrorCode.USER_NOT_FOUND));

            LocationSettingsDTO settings = LocationSettingsDTO.builder()
                    .proximityRadiusMeters(userProfile.getProximityRadiusMeters())
                    .locationSharingEnabled(userProfile.getLocationSharingEnabled())
                    .locationSharingMode(userProfile.getLocationSharingMode())
                    .build();

            return ResponseEntity.ok(new ApiResponseDTO<>(settings));
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            throw new CustomException("Failed to get location settings", ApplicationErrorCode.GENERIC_ERROR);
        }
    }

    @PutMapping
    public ResponseEntity<ApiResponseDTO<LocationSettingsDTO>> updateLocationSettings(
            @RequestBody LocationSettingsDTO settingsDTO,
            Authentication auth) {
        try {
            UUID userId = UUID.fromString(auth.getName());
            UserProfile userProfile = userProfileRepository.findById(userId)
                    .orElseThrow(() -> new CustomException("User profile not found", ApplicationErrorCode.USER_NOT_FOUND));

            // Validate proximity radius (between 100m and 50km)
            if (settingsDTO.getProximityRadiusMeters() != null) {
                double radius = settingsDTO.getProximityRadiusMeters();
                if (radius < 100 || radius > 50000) {
                    throw new CustomException("Proximity radius must be between 100 meters and 50 kilometers", 
                                            ApplicationErrorCode.GENERIC_ERROR);
                }
                userProfile.setProximityRadiusMeters(radius);
            }

            if (settingsDTO.getLocationSharingEnabled() != null) {
                userProfile.setLocationSharingEnabled(settingsDTO.getLocationSharingEnabled());
            }

            if (settingsDTO.getLocationSharingMode() != null) {
                userProfile.setLocationSharingMode(settingsDTO.getLocationSharingMode());
            }

            userProfileRepository.save(userProfile);

            LocationSettingsDTO updatedSettings = LocationSettingsDTO.builder()
                    .proximityRadiusMeters(userProfile.getProximityRadiusMeters())
                    .locationSharingEnabled(userProfile.getLocationSharingEnabled())
                    .locationSharingMode(userProfile.getLocationSharingMode())
                    .build();

            return ResponseEntity.ok(new ApiResponseDTO<>(updatedSettings));
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            throw new CustomException("Failed to update location settings", ApplicationErrorCode.GENERIC_ERROR);
        }
    }

    @PutMapping("/radius")
    public ResponseEntity<ApiResponseDTO<String>> updateProximityRadius(
            @RequestParam Double radiusMeters,
            Authentication auth) {
        try {
            UUID userId = UUID.fromString(auth.getName());
            
            // Validate proximity radius (between 100m and 50km)
            if (radiusMeters < 100 || radiusMeters > 50000) {
                throw new CustomException("Proximity radius must be between 100 meters and 50 kilometers", 
                                        ApplicationErrorCode.GENERIC_ERROR);
            }

            UserProfile userProfile = userProfileRepository.findById(userId)
                    .orElseThrow(() -> new CustomException("User profile not found", ApplicationErrorCode.USER_NOT_FOUND));

            userProfile.setProximityRadiusMeters(radiusMeters);
            userProfileRepository.save(userProfile);

            String message = String.format("Proximity radius updated to %.0f meters (%.1f km)", 
                                          radiusMeters, radiusMeters / 1000);
            
            return ResponseEntity.ok(new ApiResponseDTO<>(message));
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            throw new CustomException("Failed to update proximity radius", ApplicationErrorCode.GENERIC_ERROR);
        }
    }
}