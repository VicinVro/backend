package io.backend.demo.service.auth;

import io.backend.demo.db.auth.UserAuth;
import io.backend.demo.db.profile.UserProfile;
import io.backend.demo.model.dto.auth.UserAuthDTO;
import io.backend.demo.model.dto.users.UserDTO;
import io.backend.demo.repository.auth.UserAuthRepository;
import io.backend.demo.repository.profile.UserProfileRepository;
import io.backend.demo.service.profile.UserProfileService;
import io.backend.demo.utils.enums.AuthProvider;
import io.backend.demo.utils.jwt.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.extern.java.Log;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserAuthService {
    private static final Logger log = LoggerFactory.getLogger(UserAuthService.class);
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    @Lazy
    private UserProfileRepository userProfileRepository;
    @Autowired
    @Lazy
    private UserProfileService userProfileService;
    @Autowired
    @Lazy
    private UserAuthRepository userAuthRepository;

    public List<UserAuth> fetchUsersByIds(List<UUID> ids) {
        return userAuthRepository.findAllById(ids);
    }

    public void authenticate(String email, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
    }

    public String generateJwtToken(UUID userId) {
        return JwtUtil.generateToken(userId);
    }

    public UserAuth saveUser(UserAuth userAuth) {
        return userAuthRepository.save(userAuth);
    }

    private UserDTO createUserProfileData(UserAuthDTO userInfo, UserAuth userAuth) {
        userAuth.setEmail(userInfo.getEmail());
        if (userInfo.getAuthProvider() == AuthProvider.Manual) {
            userAuth.setProvider(AuthProvider.Manual);
            userAuth.setPassword(passwordEncoder.encode(userInfo.getPassword()));
        } else if (userInfo.getAuthProvider() == AuthProvider.Google) {
            userAuth.setGoogleAuthLogin(true);
        }
        String baseUsername = userInfo.getEmail().split("@")[0];
        userAuth = saveUser(userAuth);

        UserProfile userProfile = UserProfile.builder().id(userAuth.getId()).userName(baseUsername).fullName(userInfo.getFullName()).profileUrl(userInfo.getProfileUrl()).build();
        UserProfile userProfileSaved = userProfileService.save(userProfile);
        return new UserDTO(userAuth, userProfileSaved);
    }
    public Optional<UserAuth> findByEmail(String email) {
        return userAuthRepository.findByEmail(email);
    }
    public Optional<UserAuth> findByID(UUID id) {
        return userAuthRepository.findById(id);
    }
    public List<UserAuth> findByEmailsIn(List<String> emails) {
        return userAuthRepository.findByEmailIn(emails);
    }

    public void updateEmail(UUID id, String email) {
        userAuthRepository.findById(id).ifPresent(userAuth -> {
            userAuth.setEmail(email.toLowerCase());
            userAuthRepository.save(userAuth);
            userAuthRepository.flush();
        });
    }

}
