package io.backend.demo.controller.auth;

import io.backend.demo.db.auth.UserAuth;
import io.backend.demo.db.profile.UserProfile;
import io.backend.demo.model.api_response.ApiResponseDTO;
import io.backend.demo.model.api_response.GenericResponseData;
import io.backend.demo.model.dto.auth.OtpValidationRequest;
import io.backend.demo.model.dto.auth.PasswordResetRequestDTO;
import io.backend.demo.model.dto.auth.UserAuthDTO;
import io.backend.demo.model.dto.auth.VerifyOtpRequestDTO;
import io.backend.demo.model.dto.users.UserDTO;
import io.backend.demo.model.error.CustomException;
import io.backend.demo.repository.profile.UserProfileRepository;
import io.backend.demo.service.auth.GoogleTokenVerification;
import io.backend.demo.service.auth.UserAuthService;
import io.backend.demo.service.profile.UserProfileService;
import io.backend.demo.utils.constants.SecurityConstants;
import io.backend.demo.utils.enums.AuthProvider;
import io.backend.demo.utils.jwt.JwtUtil;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import io.backend.demo.utils.enums.ApplicationErrorCode;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class AuthController {

    @Autowired
    @Lazy
    private GoogleTokenVerification googleTokenVerifierService;
    @Autowired
    private UserProfileRepository userProfileRepository;
    @Autowired
    private UserAuthService userAuthService;
    @Autowired
    private UserProfileService userProfileService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @PostMapping("/login")
    public ApiResponseDTO<UserDTO> login(@Valid @RequestBody UserAuthDTO userInfo) {
        // Log the incoming request
        log.info("Login endpoint called with email={} and provider={}", userInfo.getEmail(), userInfo.getAuthProvider());

        try {
            UserAuth userAuth;
            if (userInfo.getAuthProvider() == AuthProvider.Manual) {
                // Log that we are processing manual login
                log.debug("Processing manual login for email={}", userInfo.getEmail());

                // Attempt to find the user
                userAuth = userAuthService.findByEmail(userInfo.getEmail().toLowerCase())
                        .orElseThrow(() -> {
                            log.warn("User not found for email={}", userInfo.getEmail());
                            return new CustomException("Account does not exist, please create one",
                                    ApplicationErrorCode.USER_NOT_FOUND);
                        });

                if (userAuth.getPassword() == null) {
                    log.warn("User has no password stored, but is trying manual login. Email={}", userAuth.getEmail());
                    throw new CustomException("You have social signup enabled. Please try using that provider",
                            ApplicationErrorCode.GENERIC_ERROR);
                }

                // Authenticate user
                log.debug("Authenticating user: {}", userAuth.getEmail());
                userAuthService.authenticate(userInfo.getEmail(), userInfo.getPassword());

                // Update last used auth provider
                userAuth.setLastUsedAuthProvider(AuthProvider.Manual);
                log.debug("Setting lastUsedAuthProvider to MANUAL for user: {}", userAuth.getEmail());

                // Save user changes
                log.debug("Saving user after authentication: {}", userAuth.getEmail());
                userAuthService.saveUser(userAuth);

                // Generate and return login response
                log.info("Login successful for user={}", userAuth.getEmail());
                return generateLoginResponse(userAuth);

            }
            else if (userInfo.getAuthProvider() == AuthProvider.Google) {
                log.debug("Processing Google login for ID token={}", userInfo.getIdToken());

                if (userInfo.getIdToken() == null) {
                    log.warn("ID token is null for Google login");
                    throw new CustomException("Google ID token is missing", ApplicationErrorCode.GENERIC_ERROR);
                }

                // Verify Google token
                GoogleIdToken googleIdToken;
                try {
                    googleIdToken = googleTokenVerifierService.verifyToken(userInfo.getIdToken());
                } catch (Exception e) {
                    log.error("Failed to verify Google ID token", e);
                    throw new CustomException("Failed to verify Google ID token", ApplicationErrorCode.GENERIC_ERROR);
                }

                // Extract and check email
                String email = googleIdToken.getPayload().getEmail();
                log.debug("Google token verified. Email={}", email);

                userAuth = userAuthService.findByEmail(email.toLowerCase())
                        .orElseThrow(() -> new CustomException("Account does not exist. Please sign up.",
                                ApplicationErrorCode.USER_NOT_FOUND));

                // Link Google if not already linked
                if (!userAuth.getProviders().contains(AuthProvider.Google)) {
                    log.debug("Linking Google provider to user={}", userAuth.getEmail());
                    userAuth.getProviders().add(AuthProvider.Google);
                    userAuthService.saveUser(userAuth);
                }

                // Return login response
                log.info("Google login successful for user={}", userAuth.getEmail());
                return generateLoginResponse(userAuth);

            }
            else {
                log.warn("Unsupported auth provider: {}", userInfo.getAuthProvider());
                throw new CustomException("Unsupported Authentication provider", ApplicationErrorCode.GENERIC_ERROR);
            }
        } catch (CustomException e) {
            log.error("CustomException during login: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during login for email={}", userInfo.getEmail(), e);
            throw new CustomException("Something went wrong", ApplicationErrorCode.GENERIC_ERROR);
        }
    }


    @PostMapping("/register")
    public ApiResponseDTO<UserDTO> register(@RequestBody @Valid UserAuthDTO userInfo) {
        try {
            if (userInfo.getEmail() != null && userAuthService.findByEmail(userInfo.getEmail().toLowerCase()).isPresent()) {
                throw new CustomException("An account with this email already exists. Please log in.", ApplicationErrorCode.GENERIC_ERROR);
            }
            UserDTO userDTO = userAuthService.createUserProfileData(userInfo);
            return new ApiResponseDTO<>(userDTO);

        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new CustomException("An unexpected error occurred. Please try again later.", ApplicationErrorCode.GENERIC_ERROR);
        }
    }

    @GetMapping("/checkIfEmailDoesNotExist")
    public ApiResponseDTO<GenericResponseData> getActiveSegmentProfile(@RequestParam("email") String email) {
        Optional<UserAuth> user = userAuthService.findByEmail(email.toLowerCase());
        if (user.isPresent()) {
            throw new CustomException("This email is already registered.", ApplicationErrorCode.USER_ALREADY_PRESENT);
        } else {
            return new ApiResponseDTO<GenericResponseData>(new GenericResponseData(1));
        }
    }

    @PostMapping("/resetPassword")
    public ApiResponseDTO<UserDTO> resetPassword(@RequestBody PasswordResetRequestDTO request) {
        try {
            boolean isValid = userAuthService.validateResetEmailOtp(request.getEmail(), request.getOtp());
            if (isValid) {
                UUID uuid = userAuthService.resetPassword(request.getOtp(), request.getNewPassword());
                // Generate a new JWT
                String jwt = JwtUtil.generateToken(uuid);
                UserAuth userAuth = userAuthService.findByID(uuid).get();
                UserProfile userProfile = userProfileService.findById(userAuth.getId()).get();
                return new ApiResponseDTO<>(new UserDTO(userAuth, userProfile), Collections.singletonMap(SecurityConstants.JWT_RESPONSE_HEADER, jwt));
            } else {
                throw new CustomException("The OTP you have entered is incorrect. Please enter the correct OTP.", ApplicationErrorCode.OTP_MISMATCH_ERROR);
            }
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new CustomException("Got error while resetting password " + e.getMessage(), ApplicationErrorCode.GENERIC_ERROR);
        }
    }

    @PostMapping("/verifyPhoneOtp")
    public ApiResponseDTO<GenericResponseData> verifyOtp(@RequestBody VerifyOtpRequestDTO phoneOtp) {
        UUID userID = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());

        if (phoneOtp == null) {
            throw new CustomException("Phone OTP is required", ApplicationErrorCode.REQUIRED_PARAMETER_MISSING_ERROR);
        }

        boolean isVerified = userAuthService.verifyOTP(userID, phoneOtp.getPhoneOtp());
        if (isVerified) {
            return new ApiResponseDTO<>(new GenericResponseData(1));
        } else {
            throw new CustomException("The OTP you have entered is incorrect. Please enter the correct OTP.", ApplicationErrorCode.OTP_MISMATCH_ERROR);
        }
    }

    @PostMapping("/verifyPasswordResetOTP")
    public ApiResponseDTO<GenericResponseData> verifyPasswordResetOTP(@RequestBody OtpValidationRequest request) {
        try {
            if (request.getOtp() == null) {
                throw new CustomException("Reset password OTP is required", ApplicationErrorCode.GENERIC_ERROR);
            }

            boolean isValid = userAuthService.validateResetEmailOtp(request.getEmail(), request.getOtp());
            if (isValid) {
                return new ApiResponseDTO<>(new GenericResponseData(1));
            } else {
                throw new CustomException("The OTP you have entered is incorrect. Please enter the correct OTP.", ApplicationErrorCode.OTP_MISMATCH_ERROR);
            }
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            throw new CustomException("Got error while verifying password reset token " + e.getMessage(), ApplicationErrorCode.GENERIC_ERROR);
        }
    }

    private ApiResponseDTO<UserDTO> generateLoginResponse(UserAuth userAuth) {
        String jwt = userAuthService.generateJwtToken(userAuth.getId());
        UserProfile userProfile = userProfileService.findById(userAuth.getId()).orElseThrow(() -> new CustomException("User profile not found", ApplicationErrorCode.USER_NOT_FOUND));
        return new ApiResponseDTO<>(new UserDTO(userAuth, userProfile), Collections.singletonMap(SecurityConstants.JWT_RESPONSE_HEADER, jwt));
    }
}