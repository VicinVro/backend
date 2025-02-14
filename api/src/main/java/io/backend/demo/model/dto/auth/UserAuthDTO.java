package io.backend.demo.model.dto.auth;

import io.backend.demo.utils.enums.AuthProvider;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAuthDTO {
    private String fullName;
    private String email;
    private String profileUrl;
    private String password;
    @Enumerated(EnumType.STRING)
    private AuthProvider authProvider;
    private String oauthToken;
    private String idToken;
    private String accessToken;
}
