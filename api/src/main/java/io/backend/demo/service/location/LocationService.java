package io.backend.demo.service.location;

import io.backend.demo.db.location.UserLocation;
import io.backend.demo.model.dto.location.NearbyUsersLocationDTO;
import io.backend.demo.model.dto.location.UserLocationUpdatesDTO;
import io.backend.demo.repository.location.LocationRepository;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class LocationService {

    @Autowired
    private final LocationRepository locationRepository;
    private final GeometryFactory geometryFactory = new GeometryFactory();

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Transactional
    public void updateUserLocation(UUID userId, double latitude, double longitude) {
        Point location = geometryFactory.createPoint(new Coordinate(longitude, latitude));
        location.setSRID(4326);

        // Get nearby users BEFORE updating location
        List<UserLocation> previousNearbyUsers = locationRepository.findNearbyUsers(location, 5.0);

        // Update user location
        UserLocation userLocation = locationRepository.findByUserId(userId)
                .orElse(new UserLocation());
        userLocation.setUserId(userId);
        userLocation.setLocation(location);
        userLocation.setLastUpdated(LocalDateTime.now());
        locationRepository.save(userLocation);

        // Get nearby users AFTER updating location
        List<UserLocation> updatedNearbyUsers = locationRepository.findNearbyUsers(location, 5.0);

        // Find users who are newly in range
        List<UserLocation> newlyEnteredUsers = updatedNearbyUsers.stream()
                .filter(user -> !previousNearbyUsers.contains(user)) // Users that were NOT in range before
                .collect(Collectors.toList());

        // Notify newly nearby users
        notifyNearbyUsers(newlyEnteredUsers, userId);
    }

    private void notifyNearbyUsers(List<UserLocation> nearbyUsers, UUID movedUserId) {
        // Fetch the moving user's own location
        UserLocation movingUserLocation = locationRepository.findByUserId(movedUserId).orElse(null);
        if (movingUserLocation == null) return;

        // Combine the nearby users + the static users already in that area
        List<UserLocation> affectedUsers = new ArrayList<>(nearbyUsers);

        // Also add static users already in the area
        List<UserLocation> staticUsers = locationRepository.findNearbyUsers(movingUserLocation.getLocation(), 5.0);
        affectedUsers.addAll(staticUsers);

        // Remove duplicates
        affectedUsers = affectedUsers.stream().distinct().collect(Collectors.toList());

        for (UserLocation user : affectedUsers) {
            // Fetch updated nearby users for each affected user
            List<UserLocation> updatedList = locationRepository.findNearbyUsers(user.getLocation(), 5.0);

            // Convert to DTO
            List<UserLocationUpdatesDTO> updatedNearbyDTOs = updatedList.stream().map(nearbyUser -> {
                UserLocationUpdatesDTO dto = new UserLocationUpdatesDTO();
                dto.setUserId(nearbyUser.getUserId());
                dto.setLatitude(nearbyUser.getLocation().getY());
                dto.setLongitude(nearbyUser.getLocation().getX());
                dto.setLastUpdated(nearbyUser.getLastUpdated());
                return dto;
            }).collect(Collectors.toList());

            // Create response
            NearbyUsersLocationDTO response = NearbyUsersLocationDTO.builder()
                    .nearbyUsers(updatedNearbyDTOs)
                    .build();

            // Send updated list to each affected user (including static ones)
            messagingTemplate.convertAndSendToUser(
                    user.getUserId().toString(),  // Destination User
                    "/queue/fetch/nearbyUsers",   // WebSocket topic
                    response                      // Updated list of nearby users
            );
        }
    }


    public List<UserLocation> getNearbyUsers(UUID userId, double radius) {
        UserLocation user = locationRepository.findById(userId).orElse(null);
        if (user == null) return List.of();

        return locationRepository.findNearbyUsers(user.getLocation(), radius);
    }
}
