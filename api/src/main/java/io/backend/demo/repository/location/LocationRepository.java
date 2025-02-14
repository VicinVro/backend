//package io.backend.demo.repository.location;
//
//import io.backend.demo.db.location.UserLocation;
//import org.locationtech.jts.geom.Point;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import java.util.List;
//import java.util.UUID;
//
//public interface LocationRepository extends JpaRepository<UserLocation, UUID> {
//
//    @Query("SELECT u FROM UserLocation u WHERE ST_DWithin(u.location, :userLocation, :radius) = TRUE")
//    List<UserLocation> findNearbyUsers(@Param("userLocation") Point userLocation, @Param("radius") double radius);
//}
