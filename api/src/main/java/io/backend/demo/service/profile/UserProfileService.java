package io.backend.demo.service.profile;

import io.backend.demo.db.auth.UserAuth;
import io.backend.demo.db.profile.UserProfile;
import io.backend.demo.model.dto.users.UserDTO;
import io.backend.demo.model.dto.users.UserProfileUpdateDTO;
import io.backend.demo.model.error.CustomException;
import io.backend.demo.repository.profile.UserProfileRepository;
import io.backend.demo.service.auth.UserAuthService;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.Period;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserProfileService {

    @Autowired
    private UserProfileRepository userProfileRepository;
    @Autowired
    @Lazy
    private UserAuthService userAuthService;

    public UserDTO getUserProfileDetails(UUID userId, Boolean isOtherUser) {
        UserProfile userProfile = userProfileRepository.findById(userId).orElseThrow(() -> new CustomException("User not found", ApplicationErrorCode.USER_NOT_FOUND));
        return convertUserToDTO(userProfile, isOtherUser);
    }

    public Optional<UserProfile> findById(UUID userId) {
        return userProfileRepository.findById(userId);
    }


    private UserDTO getUsernameProfileDetails(String userName, Boolean isOtherUser) {
        UserProfile userProfile = userProfileRepository.findByUserName(userName).orElseThrow(() -> new CustomException("User not found", ApplicationErrorCode.USER_NOT_FOUND));
        return convertUserToDTO(userProfile, isOtherUser);
    }

    @Transactional
    public UserProfile saveUser(UserProfile userProfile) {
        return userProfileRepository.save(userProfile);
    }

    public Optional<UserProfile> findByPhoneNumber(String phoneNumber) {
        return userProfileRepository.findByPhoneNumber(phoneNumber);
    }

    @Transactional
    public UserDTO updateUserProfile(UUID userID, UserProfileUpdateDTO userInfo) {
        UserProfile userProfile = userProfileRepository.findById(userID)
                .orElseThrow(() -> new CustomException("User not found", ApplicationErrorCode.USER_NOT_FOUND));

        // 🔹 Handle Unique Username Logic
        if (userInfo.getUserName() != null && !userInfo.getUserName().isEmpty()) {
            String newUsername = userInfo.getUserName();
            if (userProfileRepository.findByUserName(newUsername).isPresent()
                    && !newUsername.equals(userProfile.getUserName())) {
                newUsername = getUniqueUsername(newUsername);
            }
            userProfile.setUserName(newUsername);
        }

        // 🔹 Handle Email Uniqueness Check
        if (userInfo.getEmail() != null && !userInfo.getEmail().isEmpty()) {
            userAuthService.findByEmail(userInfo.getEmail()).ifPresent(existingUser -> {
                if (!existingUser.getId().equals(userID)) {
                    throw new CustomException("Email already taken", ApplicationErrorCode.EMAIL_ALREADY_PRESENT);
                }
            });
            userAuthService.updateEmail(userID, userInfo.getEmail().toLowerCase());
        }
        if(userInfo.getDateOfBirth()!=null){
            LocalDate today = LocalDate.now();
            LocalDate birthDate = userInfo.getDateOfBirth();
            int age = Period.between(birthDate, today).getYears();
            boolean isAdult = age >= 18;
            userProfile.setDateOfBirth(birthDate);
            userProfile.setUserAdult(isAdult);
        }

        // 🔹 Dynamically Update Provided Fields Using Reflection
        updateUserProfileFields(userProfile, userInfo);

        // 🔹 Save Updated Profile
        System.out.println("Before saving, userGen: " + userProfile.getUserGen());
        userProfileRepository.save(userProfile);
        userProfileRepository.flush();
        System.out.println("After saving, userGen: " + userProfile.getUserGen());


        return convertUserToDTO(userProfile, false);
    }

    /**
     * Dynamically updates only the fields that are provided in the DTO.
     */
    private void updateUserProfileFields(UserProfile userProfile, UserProfileUpdateDTO userInfo) {
        for (Field field : userInfo.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                System.out.println("Received userGen: " + userInfo.getUserGen());
                Object value = field.get(userInfo);
                if (value != null && !field.getName().equals("userId")) {
                    Field profileField = UserProfile.class.getDeclaredField(field.getName());
                    profileField.setAccessible(true);
                    profileField.set(userProfile, value);
                }
            } catch (NoSuchFieldException | IllegalAccessException ignored) {
                System.out.println("Skipping field: " + field.getName());
            }
        }

    }

    public void updatePhoneNumber(UUID userId, String phone) {
        userProfileRepository.findById(userId).ifPresent(userAuth -> {
            userAuth.setPhoneNumber(phone);
            userProfileRepository.save(userAuth);
        });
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

    private UserDTO convertUserToDTO(UserProfile userProfile, Boolean isOtherUser) {

        UserAuth userAuth = userAuthService.findByID(userProfile.getId())
                .orElseThrow(() -> new CustomException("User not found", ApplicationErrorCode.USER_NOT_FOUND));

        UserDTO.UserDTOBuilder dtoBuilder = UserDTO.builder()
                .id(userProfile.getId())
                .userName(userProfile.getUserName())
                .fullName(userProfile.getFullName())
                .profileUrl(userProfile.getProfileUrl());

        if (!isOtherUser) {
            dtoBuilder
                    .email(userAuth.getEmail())
                    .phoneNumber(userProfile.getPhoneNumber())
                    .createdAt(userProfile.getCreatedAt().toLocalDate())
                    .dateOfBirth(userProfile.getDateOfBirth())
                    .gender(userProfile.getGender())
                    .userProfession(userProfile.getUserProfession())
                    .userSkills(userProfile.getUserSkills())
                    .userHobbies(userProfile.getUserHobbies())
                    .userGen(userProfile.getUserGen())
                    .userInterests(userProfile.getUserInterests())
                    .userAvailability(userProfile.getUserAvailability())
                    .preferredLanguage(userProfile.getPreferredLanguage())
                    .isUserAdult(userProfile.isUserAdult())
                    .isEmailVerified(userProfile.isEmailVerified())
                    .nationality(userProfile.getNationality())
                    .userEducation(userProfile.getUserEducation());
        }
        return dtoBuilder.build();
    }


    @Transactional
    public UserProfile save(UserProfile userProfile) {
        return userProfileRepository.save(userProfile);
    }

}
