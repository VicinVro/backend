//package io.backend.demo.service.location;
//
//import io.backend.demo.db.location.UserLocation;
//import io.backend.demo.repository.location.LocationRepository;
//import org.locationtech.jts.geom.Coordinate;
//import org.locationtech.jts.geom.GeometryFactory;
//import org.locationtech.jts.geom.Point;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.UUID;
//
//@Service
//public class LocationService {
//
//    @Autowired
//    private final LocationRepository locationRepository;
//    private final GeometryFactory geometryFactory = new GeometryFactory();
//
//    public LocationService(LocationRepository locationRepository) {
//        this.locationRepository = locationRepository;
//    }
//
//    @Transactional
//    public void updateUserLocation(UUID userId, double latitude, double longitude) {
//        Point location = geometryFactory.createPoint(new Coordinate(longitude, latitude));
//        location.setSRID(4326);
//
//        UserLocation userLocation = locationRepository.findById(userId)
//                .orElse(new UserLocation());
//
//        userLocation.setUserId(userId);
//        userLocation.setLocation(location);
//        userLocation.setLastUpdated(LocalDateTime.now());
//
//        locationRepository.save(userLocation);
//    }
//
//    public List<UserLocation> getNearbyUsers(UUID userId, double radius) {
//        UserLocation user = locationRepository.findById(userId).orElse(null);
//        if (user == null) return List.of();
//
//        return locationRepository.findNearbyUsers(user.getLocation(), radius);
//    }
//}
//
