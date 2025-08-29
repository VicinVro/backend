package io.backend.demo.service.location;

import io.backend.demo.db.location.UserLocation;
import io.backend.demo.db.profile.UserProfile;
import io.backend.demo.model.dto.location.NearbyUsersLocationDTO;
import io.backend.demo.model.dto.location.UserLocationUpdatesDTO;
import io.backend.demo.model.error.CustomException;
import io.backend.demo.repository.location.LocationRepository;
import io.backend.demo.repository.profile.UserProfileRepository;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class LocationService {

    @Autowired
    private final LocationRepository locationRepository;
    
    @Autowired
    private final UserProfileRepository userProfileRepository;
    
    private final GeometryFactory geometryFactory = new GeometryFactory();

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public LocationService(LocationRepository locationRepository, UserProfileRepository userProfileRepository) {
        this.locationRepository = locationRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @Transactional
    public void updateUserLocation(UUID userId, double latitude, double longitude) {
        Point location = geometryFactory.createPoint(new Coordinate(longitude, latitude));
        location.setSRID(4326);

        // Get user's configured radius
        UserProfile userProfile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new CustomException("User profile not found", ApplicationErrorCode.USER_NOT_FOUND));
        
        // Check if location sharing is enabled
        if (!userProfile.getLocationSharingEnabled()) {
            throw new CustomException("Location sharing is disabled for this user", ApplicationErrorCode.UNAUTHORIZED_ERROR);
        }
        
        double userRadius = userProfile.getProximityRadiusMeters();

        // Get nearby users BEFORE updating location
        List<UserLocation> previousNearbyUsers = locationRepository.findNearbyUsers(longitude, latitude, userRadius);

        // Update user location with rate limiting
        UserLocation userLocation = locationRepository.findByUserId(userId)
                .orElse(new UserLocation());
        
        // Check for rate limiting (prevent updates more frequent than 30 seconds)
        if (userLocation.getLastUpdated() != null && 
            ChronoUnit.SECONDS.between(userLocation.getLastUpdated(), LocalDateTime.now()) < 30) {
            throw new CustomException("Location updates too frequent. Please wait at least 30 seconds between updates.", 
                                    ApplicationErrorCode.GENERIC_ERROR);
        }
        
        userLocation.setUserId(userId);
        userLocation.setLocation(location);
        userLocation.setLastUpdated(LocalDateTime.now());
        locationRepository.save(userLocation);

        // Get nearby users AFTER updating location
        List<UserLocation> updatedNearbyUsers = locationRepository.findNearbyUsers(longitude, latitude, userRadius);

        // Find users who are newly in range
        List<UserLocation> newlyEnteredUsers = updatedNearbyUsers.stream()
                .filter(user -> !previousNearbyUsers.contains(user)) // Users that were NOT in range before
                .collect(Collectors.toList());

        // Find users who left the range
        List<UserLocation> usersWhoLeft = previousNearbyUsers.stream()
                .filter(user -> !updatedNearbyUsers.contains(user)) // Users that were in range before but NOT now
                .collect(Collectors.toList());

        // Notify newly nearby users
        notifyNearbyUsers(newlyEnteredUsers, userId);
        
        // Notify users who were affected by someone leaving their area
        notifyUsersAboutDeparture(usersWhoLeft, userId);
    }

    private void notifyNearbyUsers(List<UserLocation> nearbyUsers, UUID movedUserId) {
        // Fetch the moving user's own location
        UserLocation movingUserLocation = locationRepository.findByUserId(movedUserId).orElse(null);
        if (movingUserLocation == null) return;

        // Combine the nearby users + the static users already in that area
        List<UserLocation> affectedUsers = new ArrayList<>(nearbyUsers);

        // Get moving user's profile for their radius
        UserProfile movingUserProfile = userProfileRepository.findById(movedUserId)
                .orElse(null);
        if (movingUserProfile == null) return;
        
        double movingUserRadius = movingUserProfile.getProximityRadiusMeters();
        
        // Also add static users already in the area
        List<UserLocation> staticUsers = locationRepository.findNearbyUsers(
                movingUserLocation.getLocation().getX(), 
                movingUserLocation.getLocation().getY(), 
                movingUserRadius);
        affectedUsers.addAll(staticUsers);

        // Remove duplicates
        affectedUsers = affectedUsers.stream().distinct().collect(Collectors.toList());

        for (UserLocation user : affectedUsers) {
            // Get each user's configured radius
            UserProfile userProfile = userProfileRepository.findById(user.getUserId()).orElse(null);
            if (userProfile == null || !userProfile.getLocationSharingEnabled()) continue;
            
            double userRadius = userProfile.getProximityRadiusMeters();
            
            // Fetch updated nearby users for each affected user
            List<UserLocation> updatedList = locationRepository.findNearbyUsers(
                    user.getLocation().getX(), 
                    user.getLocation().getY(), 
                    userRadius);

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

    private void notifyUsersAboutDeparture(List<UserLocation> usersWhoLeft, UUID movedUserId) {
        // Notify each user who was left behind that their nearby list has changed
        for (UserLocation userWhoWasLeft : usersWhoLeft) {
            // Get their profile and check privacy settings
            UserProfile userProfile = userProfileRepository.findById(userWhoWasLeft.getUserId()).orElse(null);
            if (userProfile == null || !userProfile.getLocationSharingEnabled()) continue;
            
            double userRadius = userProfile.getProximityRadiusMeters();
            
            // Get their updated nearby users list (without the person who left)
            List<UserLocation> updatedNearbyList = locationRepository.findNearbyUsers(
                    userWhoWasLeft.getLocation().getX(), 
                    userWhoWasLeft.getLocation().getY(), 
                    userRadius);

            // Convert to DTO
            List<UserLocationUpdatesDTO> updatedNearbyDTOs = updatedNearbyList.stream().map(nearbyUser -> {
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

            // Send updated list to user (now without the person who left)
            messagingTemplate.convertAndSendToUser(
                    userWhoWasLeft.getUserId().toString(),
                    "/queue/fetch/nearbyUsers",
                    response
            );
        }
    }


    public List<UserLocation> getNearbyUsers(UUID userId, double radius) {
        UserLocation user = locationRepository.findById(userId).orElse(null);
        if (user == null) return List.of();

        return locationRepository.findNearbyUsers(user.getLocation().getX(), user.getLocation().getY(), radius);
    }
}
