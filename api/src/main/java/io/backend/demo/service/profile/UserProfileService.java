package io.backend.demo.service.profile;

import io.backend.demo.db.auth.UserAuth;
import io.backend.demo.db.profile.UserProfile;
import io.backend.demo.model.dto.users.UserDTO;
import io.backend.demo.model.error.CustomException;
import io.backend.demo.repository.profile.UserProfileRepository;
import io.backend.demo.service.auth.UserAuthService;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserProfileService {

    @Autowired
    private UserProfileRepository userProfileRepository;
    @Autowired
    private UserAuthService userAuthService;

    public UserDTO getUserProfileDetails(UUID userId, Boolean isOtherUser) {
        UserProfile userProfile = userProfileRepository.findById(userId).orElseThrow(() -> new CustomException("User not found", ApplicationErrorCode.USER_NOT_FOUND));
        return convertUserToDTO(userProfile, isOtherUser);
    }

    private UserDTO convertUserToDTO(UserProfile user, Boolean isOtherUser) {

        UserAuth userAuth = userAuthService.findByID(user.getId()).orElseThrow(() -> new CustomException("User not found", ApplicationErrorCode.USER_NOT_FOUND));

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUserName(user.getUserName());
        dto.setFullName(user.getFullName());
        dto.setEmail(userAuth.getEmail());
        dto.setProfileUrl(user.getProfileUrl());
        if (!isOtherUser) {
            dto.setEmail(userAuth.getEmail());
            dto.setPhoneNumber(user.getPhoneNumber());
            dto.setCreatedAt(user.getCreatedAt().toLocalDate());
            dto.setGender(user.getGender());
        }
        return dto;
    }

    private UserDTO getUsernameProfileDetails(String userName, Boolean isOtherUser) {
        UserProfile userProfile = userProfileRepository.findByUserName(userName).orElseThrow(() -> new CustomException("User not found", ApplicationErrorCode.USER_NOT_FOUND));
        return convertUserToDTO(userProfile, isOtherUser);
    }

    public UserProfile saveUser(UserProfile userProfile) {
        return userProfileRepository.save(userProfile);
    }

    public Optional<UserProfile> findByPhoneNumber(String phoneNumber) {
        return userProfileRepository.findByPhoneNumber(phoneNumber);
    }

    public String getUniqueUsername(String baseUserName) {
        String username = baseUserName;
        int counter = 0;
        int length = baseUserName.length();
        while (length > 0 && Character.isDigit(baseUserName.charAt(length - 1))) {
            length--;
        }
        String basePart = baseUserName.substring(0, length);
        String digitPart = baseUserName.substring(length);
        if (!digitPart.isEmpty()) {
            counter = Integer.parseInt(digitPart);
            username = basePart;
        }
        while (userProfileRepository.findByUserName(username).isPresent()) {
            counter++;
            username = basePart + counter;
        }
        return username;
    }

    public UserProfile save(UserProfile userProfile) {
        return userProfileRepository.save(userProfile);
    }

    ;

}
