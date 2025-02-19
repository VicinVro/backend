package io.backend.demo.model.dto.users;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.backend.demo.db.auth.UserAuth;
import io.backend.demo.db.profile.UserProfile;
import io.backend.demo.utils.enums.*;
import io.backend.demo.utils.enums.profile.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDTO {
    private UUID id;
    private String email;
    private List<AuthProvider> accountCreationProviders;
    private AuthProvider lastUsedAuthProvider;
    private String profileUrl;
    private String userName;
    private String fullName;
    private Gender gender;
    private LocalDate dateOfBirth;
    private String phoneNumber;
    private Boolean isPhoneVerified;
    private Boolean isEmailVerified;
    private Boolean isUserAdult;
    private Nationality nationality;
    private UserProfession userProfession;
    private UserSkills userSkills;
    private UserHobbies userHobbies;
    private UserInterests userInterests;
    private UserAvailability userAvailability;
    private UserGen userGen;
    private Map<UserEducationType, String> userEducation;
    private PreferredLanguage preferredLanguage;
    private LocalDate createdAt;
    private OffsetDateTime updatedAt;

    public UserDTO(UserAuth userAuth, UserProfile userProfile) {
        this.id = userAuth.getId();
        this.email = userAuth.getEmail();
        this.lastUsedAuthProvider = userAuth.getLastUsedAuthProvider();
        this.accountCreationProviders = userAuth.getProviders();
        this.profileUrl = userProfile.getProfileUrl();
        this.userName = userProfile.getUserName();
        this.fullName = userProfile.getFullName();
        this.gender = userProfile.getGender();
        this.dateOfBirth = userProfile.getDateOfBirth();
        this.phoneNumber = userProfile.getPhoneNumber();
        this.isPhoneVerified = userAuth.isPhoneVerified();
        this.isEmailVerified = userProfile.isEmailVerified();
        this.isUserAdult = userProfile.isUserAdult();
        this.nationality = userProfile.getNationality();
        this.userProfession = userProfile.getUserProfession();
        this.userSkills = userProfile.getUserSkills();
        this.userHobbies = userProfile.getUserHobbies();
        this.userInterests = userProfile.getUserInterests();
        this.userAvailability = userProfile.getUserAvailability();
        this.userGen = userProfile.getUserGen();
        this.userEducation = userProfile.getUserEducation();
        this.preferredLanguage = userProfile.getPreferredLanguage();
        this.createdAt = userProfile.getCreatedAt().toLocalDate();
        this.updatedAt = userProfile.getUpdatedAt();
    }
}
