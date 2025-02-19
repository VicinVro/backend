package io.backend.demo.service.auth;

import io.backend.demo.db.auth.UserAuth;
import io.backend.demo.db.profile.UserProfile;
import io.backend.demo.model.dto.auth.UserAuthDTO;
import io.backend.demo.model.dto.users.UserDTO;
import io.backend.demo.model.dto.users.UserProfileUpdateDTO;
import io.backend.demo.model.error.CustomException;
import io.backend.demo.repository.auth.UserAuthRepository;
import io.backend.demo.repository.profile.UserProfileRepository;
import io.backend.demo.service.notifications.EmailService;
import io.backend.demo.service.profile.UserProfileService;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import io.backend.demo.utils.enums.AuthProvider;
import io.backend.demo.utils.jwt.JwtUtil;
import io.backend.demo.utils.otp.OTPGenerator;
import io.backend.demo.utils.otp.PhoneNumberUtils;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.java.Log;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserAuthService {
    private static final Logger log = LoggerFactory.getLogger(UserAuthService.class);
    @Autowired
    AuthenticationManager authenticationManager;
    @Value("${phone.otp.validation.skip}")
    private boolean skipPhoneOtpValidation;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    @Lazy
    private UserProfileService userProfileService;
    @Autowired
    @Lazy
    private UserAuthRepository userAuthRepository;

    @Autowired
    private EmailService emailService;
    public List<UserAuth> fetchUsersByIds(List<UUID> ids) {
        return userAuthRepository.findAllById(ids);
    }

    public void authenticate(String email, String password) {
        System.out.println("AuthService.authenticate() called for " + email);

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
    }

    @Transactional
    @Async
    public void generateResetOtpAndSendEmail(String email) {
        Optional<UserAuth> userAuthOptional = userAuthRepository.findByEmail(email);
        if (userAuthOptional.isPresent()) {
            UserAuth userAuth = userAuthOptional.get();
            String otp = OTPGenerator.generateOTP();
            userAuth.setResetPasswordOtp(otp);
            userAuth.setResetPasswordOtpExpiry(OffsetDateTime.now(ZoneOffset.UTC).plusHours(10));
            userAuthRepository.save(userAuth);
            sendResetTokenEmail(userAuth);
        } else {
            throw new CustomException("User not found", ApplicationErrorCode.USER_NOT_FOUND);
        }
    }

    @Transactional
    @Async
    public UserDTO updateProfile(UserAuthDTO userInfo,UserAuth userAuth) {
        if (userInfo.getAuthProvider() == AuthProvider.Google) {
            userAuth.setGoogleAuthLogin(true);
            //userAuth.setGoogleOauthAccessToken(userInfo.getOauthToken());
        }

        if (userInfo.getAuthProvider() == AuthProvider.Manual) {
            userAuth.setProvider(AuthProvider.Manual);
            userAuth.setPassword(passwordEncoder.encode(userInfo.getPassword()));
            if (userInfo.getEmail() != null) {
                userAuth.setEmail(userInfo.getEmail().toLowerCase());
            }
        } else if (userInfo.getAuthProvider() == AuthProvider.Google) {
            userAuth.setGoogleAuthLogin(true);
            userAuth.setProvider(AuthProvider.Google);
            //userAuth.setGoogleOauthAccessToken(userInfo.getOauthToken());
        }

        String baseUsername = userAuth.getEmail().split("@")[0];
        UserDTO user = userProfileService.updateUserProfile(userAuth.getId(), UserProfileUpdateDTO.builder().fullName(userInfo.getFullName()).userName(baseUsername).build());

        saveUser(userAuth);
        return user;
    }


    public String generateJwtToken(UUID userId) {
        return JwtUtil.generateToken(userId);
    }

    @Transactional
    public UserAuth saveUser(UserAuth userAuth) {
        return userAuthRepository.save(userAuth);
    }

    @Transactional
    public UserDTO createUserProfileData(UserAuthDTO userInfo) {
        UserAuth userAuth = new UserAuth();
        userAuth.setEmail(userInfo.getEmail().toLowerCase());
        userAuth.setProvider(userInfo.getAuthProvider());
        if (userInfo.getAuthProvider() != null) {
            userAuth.setLastUsedAuthProvider(AuthProvider.valueOf(userInfo.getAuthProvider().name()));
        }

        if (userInfo.getAuthProvider() == AuthProvider.Manual) {
            userAuth.setProviders(Collections.singletonList(AuthProvider.Manual));
            userAuth.setPassword(passwordEncoder.encode(userInfo.getPassword()));
            userAuth.setPhoneVerified(false);
        } else if (userInfo.getAuthProvider() == AuthProvider.Google) {
            userAuth.setGoogleAuthLogin(true);
            userAuth.setPhoneVerified(false);
        } else {
            throw new CustomException("Unsupported authentication provider", ApplicationErrorCode.GENERIC_ERROR);
        }

        userAuth = saveUser(userAuth);

        UserProfile userProfile = UserProfile.builder()
                .id(userAuth.getId())
                .userName(userInfo.getEmail().split("@")[0]) // Extracting username from email
                .fullName(userInfo.getFullName())
                .profileUrl(userInfo.getProfileUrl())
                .build();

        UserProfile savedProfile = userProfileService.save(userProfile);

        // Return UserDTO
        return new UserDTO(userAuth, savedProfile);
    }


    public Optional<UserAuth> findByEmail(String email) {
        return userAuthRepository.findByEmail(email);
    }
    public boolean verifyOTP(UUID id, String enteredOTP) {
        Optional<UserAuth> userOptional = userAuthRepository.findById(id);

        if (userOptional.isPresent()) {
            UserAuth userAuth = userOptional.get();

            if (userAuth.getPhoneOtpExpiry() != null && userAuth.getPhoneOtpExpiry().isBefore(OffsetDateTime.now(ZoneOffset.UTC))) {
                throw new CustomException("OTP has expired", ApplicationErrorCode.OTP_MISMATCH_ERROR);
            }

            if (enteredOTP.equals(userAuth.getPhoneOtp()) || skipPhoneOtpValidation) {
                userAuth.setPhoneVerified(true);
                userAuth.setPhoneOtp(null);
                userAuth.setPhoneOtpExpiry(null);
                userAuthRepository.save(userAuth);
                return true;
            }

            throw new CustomException("Invalid OTP", ApplicationErrorCode.OTP_MISMATCH_ERROR);
        }

        throw new CustomException("User not found", ApplicationErrorCode.USER_NOT_FOUND);
    }
    public Optional<UserAuth> findByID(UUID id) {
        return userAuthRepository.findById(id);
    }

    public List<UserAuth> findByEmailsIn(List<String> emails) {
        return userAuthRepository.findByEmailIn(emails);
    }

    @Transactional
    public UUID resetPassword(String otp, String newPassword) {
        Optional<UserAuth> userOptional = userAuthRepository.findByResetPasswordOtp(otp);

        UserAuth userAuth = userOptional.get();
        userAuth.setPassword(passwordEncoder.encode(newPassword));
        userAuth.setResetPasswordOtp(null);
        userAuth.setResetPasswordOtpExpiry(null);
        userAuthRepository.save(userAuth);
        return userAuth.getId();

    }


    public void sendOTPForVerification(UUID id, String phoneNumber) {

        String otp = OTPGenerator.generateOTP();

        if(!PhoneNumberUtils.isE164Formatted(phoneNumber)){
            Optional<String> parsedPhoneNumber = PhoneNumberUtils.toE164(phoneNumber,"IN");
            if(parsedPhoneNumber.isEmpty()){
                throw new CustomException("Wrong formatted phone number", ApplicationErrorCode.PHONE_NUMBER_FORMATTED_ERROR);
            }
        }
        Optional<UserProfile> phonePresent = userProfileService.findByPhoneNumber(phoneNumber);
        Optional<UserAuth> userOptional = userAuthRepository.findById(id);
        Optional<UserAuth> userWithSamePhone = phonePresent.flatMap(userProfile -> userAuthRepository.findById(userProfile.getId()));
        if (userOptional.isPresent()) {
            UserAuth userAuth = userOptional.get();
            if (phonePresent.isPresent() &&
                    !phonePresent.get().getId().equals(userAuth.getId()) &&
                    (userWithSamePhone.isPresent() && userWithSamePhone.get().isPhoneVerified())) {

//                LOG.error("Phone already attached with id " + phonePresent.get().getId());
                throw new CustomException("Phone number already associated with another user", ApplicationErrorCode.PHONE_ALREADY_ATTACHED_ERROR);
            }

            userAuth.setPhoneOtp(otp);
            userProfileService.updatePhoneNumber(userAuth.getId(), phoneNumber);
            userAuth.setPhoneOtpExpiry(OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(5)); // OTP is valid for 5 minutes
            userAuthRepository.save(userAuth);

            //smsService.sendOTP(phoneNumber, otp); // Uncomment this line when smsService is ready
        } else {
            throw new CustomException("User not found", ApplicationErrorCode.USER_NOT_FOUND);
        }
    }

    @Transactional(readOnly = true)
    public boolean validateResetEmailOtp(String email, String otp) {
        Optional<UserAuth> userOptional = userAuthRepository.findByEmailAndResetPasswordOtp(email, otp);

        return userOptional.isPresent() &&
                userOptional.get().getResetPasswordOtpExpiry() != null &&
                userOptional.get().getResetPasswordOtpExpiry().isAfter(OffsetDateTime.now(ZoneOffset.UTC));
    }

    public void updateEmail(UUID id, String email) {
        userAuthRepository.findById(id).ifPresent(userAuth -> {
            userAuth.setEmail(email.toLowerCase());
            userAuthRepository.save(userAuth);
            userAuthRepository.flush();
        });
    }

    private void sendResetTokenEmail(UserAuth userAuth) {

        UserProfile user = userProfileService.findById(userAuth.getId()).orElseThrow(() -> new CustomException("User not found", ApplicationErrorCode.USER_NOT_FOUND));

        String subject = "Password Reset Request";

        // Create the HTML template with OTP
        String htmlTemplate = "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset=\"UTF-8\">" +
                "<title>Password Reset Request</title>" +
                "</head>" +
                "<body>" +
                "<h2>Password Reset Request</h2>" +
                "<p>Dear " + user.getFullName() + ",</p>" +
                "<p>We received a request to reset your password. Use the OTP below to reset it:</p>" +
                "<h3 style=\"background-color: #4CAF50; color: white; padding: 10px 20px; text-align: center;\">" + userAuth.getResetPasswordOtp() + "</h3>" +
                "<p>If you did not request a password reset, please ignore this email or contact support if you have questions.</p>" +
                "<p>Thanks,<br>Your Company Name</p>" +
                "</body>" +
                "</html>";


        String userFullName = user.getFullName() != null ? user.getFullName() : "User";
        String message = htmlTemplate.replace("{{userFullName}}", userFullName);

        emailService.sendEmail(userAuth.getEmail(), subject, message);
    }
}
