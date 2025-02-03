package io.backend.demo.model.dto.auth;

import io.backend.demo.utils.enums.AuthProvider;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAuthDTO {
    private String userName;
    private String fullName;
    private String email;
    private String profileUrl;
    private String password;
    private AuthProvider authProvider;
    private String accessToken;
}
