package io.backend.demo.controller.location;

import io.backend.demo.db.location.UserLocation;
import io.backend.demo.model.api_response.ApiResponseDTO;
import io.backend.demo.model.dto.location.UserLocationUpdatesDTO;
import io.backend.demo.model.error.CustomException;
import io.backend.demo.service.location.LocationService;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class LocationController {

    @Autowired
    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @MessageMapping("/api/v1/users/location/update")
    @SendToUser("/api/v1/users/queue/nearbyUsers")
    public ApiResponseDTO<NearbyUsersLocationDTO> updateLocation(UserLocationUpdatesDTO locationUpdateDto) {
        try {
            locationService.updateUserLocation(
                    locationUpdateDto.getUserId(),
                    locationUpdateDto.getLatitude(),
                    locationUpdateDto.getLongitude()
            );

            List<UserLocation> nearby = locationService.getNearbyUsers(
                    locationUpdateDto.getUserId(),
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

            return new ApiResponseDTO<>(response);
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            throw new CustomException("Something went wrong", ApplicationErrorCode.GENERIC_ERROR);
        }
    }
}
