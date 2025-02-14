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
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import io.backend.demo.utils.enums.ApplicationErrorCode;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class AuthController {

    private GoogleTokenVerification googleTokenVerifierService;

    @Autowired
    private UserProfileRepository userProfileRepository;
    @Autowired
    private UserAuthService userAuthService;
    @Autowired
    private UserProfileService userProfileService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ApiResponseDTO<UserDTO> login(@Valid @RequestBody UserAuthDTO userInfo) {
        try {
            UserAuth userAuth;
            if (userInfo.getAuthProvider() == AuthProvider.Manual) {
                userAuth = userAuthService.findByEmail(userInfo.getEmail().toLowerCase()).orElseThrow(() -> new CustomException("Account does not exist, please create one", ApplicationErrorCode.USER_NOT_FOUND));
                if (userAuth.getPassword() == null) {
                    throw new CustomException("You have social signup enabled.Please try using that provider", ApplicationErrorCode.GENERIC_ERROR);
                }
                userAuthService.authenticate(userInfo.getEmail(), userInfo.getPassword());
                userAuth.setLastUsedAuthProvider(AuthProvider.Manual);
                userAuthService.saveUser(userAuth);
                return generateLoginResponse(userAuth);
            } else if (userInfo.getAuthProvider() == AuthProvider.Google) {
                if (userInfo.getIdToken() == null) {
                    throw new CustomException("Google ID token is missing", ApplicationErrorCode.GENERIC_ERROR);
                }

                GoogleIdToken googleIdToken;
                try {
                    googleIdToken = googleTokenVerifierService.verifyToken(userInfo.getIdToken());
                } catch (Exception e) {
                    throw new CustomException("Failed to verify Google ID token", ApplicationErrorCode.GENERIC_ERROR);
                }
                String email = googleIdToken.getPayload().getEmail();
                userAuth = userAuthService.findByEmail(email.toLowerCase()).orElseThrow(() -> new CustomException("Account does not exist. Please sign up.", ApplicationErrorCode.USER_NOT_FOUND));

                // If user exists but doesn't have Google linked, link it
                if (!userAuth.getProviders().contains(AuthProvider.Google)) {
                    userAuth.getProviders().add(AuthProvider.Google);
                    //userAuth.setGoogleOauthAccessToken(userInfo.getOauthToken());
                    userAuthService.saveUser(userAuth);
                }

                return generateLoginResponse(userAuth);
            } else {
                throw new CustomException("Unsupported Authentication provider", ApplicationErrorCode.GENERIC_ERROR);
            }
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            throw new CustomException("Something went wrong", ApplicationErrorCode.GENERIC_ERROR);
        }
    }

    @PostMapping("/register")
    public ApiResponseDTO<UserDTO> register(@RequestBody @Valid UserAuthDTO userInfo) {
        try {
            // Check if email already exists
            if (userInfo.getEmail() != null && userAuthService.findByEmail(userInfo.getEmail().toLowerCase()).isPresent()) {
                throw new CustomException("An account with this email already exists. Please log in.", ApplicationErrorCode.GENERIC_ERROR);
            }

            // Create UserAuth
            UserAuth userAuth = new UserAuth();
            userAuth.setEmail(userInfo.getEmail().toLowerCase());
            userAuth.setProvider(userInfo.getAuthProvider());
            userAuth.setPassword(passwordEncoder.encode(userInfo.getPassword()));
            userAuth.setLastUsedAuthProvider(userInfo.getAuthProvider());

            // Save UserAuth
            UserAuth savedUser = userAuthService.saveUser(userAuth);

            // Create and save UserProfile
            UserProfile userProfile = UserProfile.builder()
                    .fullName(userInfo.getFullName())
                    .profileUrl(userInfo.getProfileUrl())
                    .build();

            // Ensure username is not null or empty
            if (userInfo.getFullName() != null && !userInfo.getFullName().trim().isEmpty()) {
                String newUsername = userInfo.getFullName().trim();
                if (userProfileRepository.findByUserName(newUsername).isPresent()) {
                    newUsername = userProfileService.getUniqueUsername(newUsername);
                }
                userProfile.setUserName(newUsername);
            } else {
                // Generate a default username based on email prefix or full name
                String baseUsername = generateDefaultUsername(userInfo);
                userProfile.setUserName(userProfileService.getUniqueUsername(baseUsername));
            }

            UserProfile savedProfile = userProfileService.saveUser(userProfile);
            System.out.println("Saved UserProfile ID: " + savedProfile.getId()); // Debugging

            UserDTO userDTO = UserDTO.builder()
                    .id(savedUser.getId())
                    .email(userInfo.getEmail())
                    .fullName(userInfo.getFullName())
                    .userName(savedProfile.getUserName())
                    .profileUrl(userInfo.getProfileUrl())
                    .build();

            return new ApiResponseDTO<>(userDTO);

        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new CustomException("An unexpected error occurred. Please try again later.", ApplicationErrorCode.GENERIC_ERROR);
        }
    }

    // Helper method to generate a default username
    private String generateDefaultUsername(UserAuthDTO userInfo) {
        if (userInfo.getEmail() != null) {
            return userInfo.getEmail().split("@")[0]; // Use email prefix as default username
        } else if (userInfo.getFullName() != null) {
            return userInfo.getFullName().replaceAll("\\s+", "").toLowerCase(); // Use full name (without spaces)
        }
        return "user" + System.currentTimeMillis(); // Fallback username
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