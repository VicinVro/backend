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


    @Query(value = "SELECT * FROM app.user_location u WHERE ST_DWithin(u.location::geography, CAST(ST_SetSRID(ST_MakePoint(?1, ?2), 4326) AS geography), ?3)", nativeQuery = true)
    List<UserLocation> findNearbyUsers(@Param("longitude") double longitude, @Param("latitude") double latitude, @Param("radius") double radius);
}
