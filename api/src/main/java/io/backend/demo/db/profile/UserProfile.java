package io.backend.demo.db.profile;

import io.backend.demo.helpers.UserEducationConverter;
import io.backend.demo.utils.enums.Gender;
import io.backend.demo.utils.enums.Nationality;
import io.backend.demo.utils.enums.profile.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user_profile")
@Builder
public class UserProfile {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "profile_url")
    private String profileUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private Gender gender;

    @Column(name = "username" , nullable = false , unique = true)
    private String userName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_profession")
    private UserProfession userProfession;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_skills")
    private UserSkills userSkills;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_hobbies")
    private UserHobbies userHobbies;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_interests")
    private UserInterests userInterests;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_availability")
    private UserAvailability userAvailability;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_gen")
    private UserGen userGen;

    @Convert(converter = UserEducationConverter.class)
    @Column(name="user_education", columnDefinition = "TEXT")
    private Map<UserEducationType, String> userEducation;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_lang")
    private PreferredLanguage preferredLanguage;

    @Column(name = "is_user_adult")
    private boolean isUserAdult;

    @Enumerated(EnumType.STRING)
    @Column(name = "nationality")
    private Nationality nationality;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "is_email_verified", nullable = false)
    private boolean isEmailVerified = false;

    @Column(name = "proximity_radius_meters")
    private Double proximityRadiusMeters = 5000.0; // default 5km

    @Column(name = "location_sharing_enabled", nullable = false)
    private Boolean locationSharingEnabled = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "location_sharing_mode")
    private LocationSharingMode locationSharingMode = LocationSharingMode.PUBLIC;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;


    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void OnUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
