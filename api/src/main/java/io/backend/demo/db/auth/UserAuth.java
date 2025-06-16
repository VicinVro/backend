package io.backend.demo.db.auth;


import io.backend.demo.utils.enums.AuthProvider;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_auth")
public class UserAuth {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Column(name = "password")
    private String password;

    @Column(name = "reset_password_otp")
    private String resetPasswordOtp;

    @Column(name = "phone_otp")
    private String phoneOtp;

    @Column(name = "is_phone_no_verified", nullable = false)
    private boolean isPhoneVerified = false;

    @Column(name = "phone_otp_expiry")
    private OffsetDateTime phoneOtpExpiry;

    @Column(name = "reset_password_otp_expiry")
    private OffsetDateTime resetPasswordOtpExpiry;

    @Column(name = "email_confirmed_at")
    private OffsetDateTime emailConfirmedAt;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_auth_providers", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false)
    private List<AuthProvider> providers = new ArrayList<>();

    @Column(name = "google_user_id")
    private String googleUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "create_profile_auth_provider", nullable = false)
    private AuthProvider provider;

    @Column(name = "google_auth_login")
    private Boolean googleAuthLogin;

    @Enumerated(EnumType.STRING)
    @Column(name = "last_auth_provider", nullable = false)
    private AuthProvider lastUsedAuthProvider;


    @Column(name = "google_access_token_oauth")
    private String googleOauthAccessToken;

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
