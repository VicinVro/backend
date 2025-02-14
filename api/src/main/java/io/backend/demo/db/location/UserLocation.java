//package io.backend.demo.db.location;
//
//import jakarta.persistence.*;
//import lombok.Data;
//import org.locationtech.jts.geom.Point;
//import java.time.LocalDateTime;
//import java.util.UUID;
//
//@Data
//@Entity
//@Table(name = "user_location")
//public class UserLocation {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.AUTO)
//    private UUID id;
//
//    @Column(nullable = false, unique = true)
//    private UUID userId;
//
//    @Column(columnDefinition = "GEOMETRY(Point, 4326)", nullable = false)
//    private Point location;
//
//    @Column(nullable = false)
//    private LocalDateTime lastUpdated = LocalDateTime.now();
//
//}
