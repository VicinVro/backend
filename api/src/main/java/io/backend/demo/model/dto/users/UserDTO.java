package io.backend.demo.model.dto.users;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.backend.demo.db.auth.UserAuth;
import io.backend.demo.db.profile.UserProfile;
import io.backend.demo.utils.enums.AuthProvider;
import io.backend.demo.utils.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDTO {
    private UUID id;
    private String email;
    private List<AuthProvider> authProviders;
    private AuthProvider lastUsedAuthProvider;
    private String profileUrl;
    private String userName;
    private String fullName;
    private Gender gender;
    private String phoneNumber;
    private LocalDate createdAt;

    public UserDTO(UserAuth userAuth, UserProfile userProfile) {
        this.id = userAuth.getId();
        this.email = userAuth.getEmail();
        this.lastUsedAuthProvider = userAuth.getLastUsedAuthProvider();
        this.profileUrl = userProfile.getProfileUrl();
        this.userName = userProfile.getUserName();
        this.fullName = userProfile.getFullName();
        this.createdAt = userAuth.getCreatedAt().toLocalDate();
        this.gender = userProfile.getGender();
    }
}
