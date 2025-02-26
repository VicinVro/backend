package io.backend.demo.repository.location;

import io.backend.demo.db.location.UserLocation;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LocationRepository extends JpaRepository<UserLocation, UUID> {
    Optional<UserLocation> findByUserId(UUID userId);


    @Query("SELECT u FROM UserLocation u WHERE function('ST_DWithin', u.location, :userLocation, :radius) = true")
    List<UserLocation> findNearbyUsers(@Param("userLocation") Point userLocation, @Param("radius") double radius);
}
