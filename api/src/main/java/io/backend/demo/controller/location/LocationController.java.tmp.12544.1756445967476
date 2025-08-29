package io.backend.demo.controller.location;

import io.backend.demo.db.location.UserLocation;
import io.backend.demo.model.api_response.ApiResponseDTO;
import io.backend.demo.model.dto.location.NearbyUsersLocationDTO;
import io.backend.demo.model.dto.location.UserLocationUpdatesDTO;
import io.backend.demo.model.error.CustomException;
import io.backend.demo.service.auth.UserAuthService;
import io.backend.demo.service.location.LocationService;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
public class LocationController {

    @Autowired
    private final LocationService locationService;
    private static final Logger log = LoggerFactory.getLogger(UserAuthService.class);

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @MessageMapping("/location/update")
    @SendToUser("/queue/fetch/nearbyUsers")
    public ApiResponseDTO<NearbyUsersLocationDTO> updateLocation(
            @Payload UserLocationUpdatesDTO locationUpdateDto,
            SimpMessageHeaderAccessor headerAccessor) {
        try {
            // Extract authenticated user ID from WebSocket session
            Authentication auth = (Authentication) headerAccessor.getUser();
            if (auth == null) {
                throw new CustomException("Authentication required for location updates", ApplicationErrorCode.UNAUTHORIZED_ERROR);
            }
            
            // Use authenticated user ID instead of payload user ID for security
            UUID authenticatedUserId = UUID.fromString(auth.getName());
            
            locationService.updateUserLocation(
                    authenticatedUserId,
                    locationUpdateDto.getLatitude(),
                    locationUpdateDto.getLongitude()
            );

            List<UserLocation> nearby = locationService.getNearbyUsers(
                    authenticatedUserId,
                    locationUpdateDto.getRadius()
            );

            List<UserLocationUpdatesDTO> nearbyUsers = nearby.stream().map(user -> {
                UserLocationUpdatesDTO dto = new UserLocationUpdatesDTO();
                dto.setUserId(user.getUserId());
                dto.setLatitude(user.getLocation().getY());
                dto.setLongitude(user.getLocation().getX());
                dto.setLastUpdated(user.getLastUpdated());
                return dto;
            }).collect(Collectors.toList());

            NearbyUsersLocationDTO response = NearbyUsersLocationDTO.builder()
                    .nearbyUsers(nearbyUsers)
                    .build();
            log.info("Nearby users: {}", response);
            return new ApiResponseDTO<>(response);
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            throw new CustomException("Something went wrong", ApplicationErrorCode.GENERIC_ERROR);
        }
    }
}
