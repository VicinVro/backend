package io.backend.demo.controller.profile;

import io.backend.demo.model.api_response.ApiResponseDTO;
import io.backend.demo.model.dto.users.UserDTO;
import io.backend.demo.model.dto.users.UserProfileUpdateDTO;
import io.backend.demo.model.error.CustomException;
import io.backend.demo.service.profile.UserProfileService;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users/profile")
public class ProfileController {

    @Autowired
    private UserProfileService userProfileService;

    @PostMapping("/update")
    public ApiResponseDTO<UserDTO> updateProfile(@RequestBody UserProfileUpdateDTO userProfileUpdateDTO) {
        try {
            UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
            UserDTO userDTO = userProfileService.updateUserProfile(userId, userProfileUpdateDTO);
            return new ApiResponseDTO<>(userDTO);

        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            throw new CustomException("An unexpected error occurred. Please try again later.", ApplicationErrorCode.GENERIC_ERROR);
        }
    }

    @GetMapping("/info")
    public ApiResponseDTO<UserDTO> getUserProfileDetails() {
        try {
            UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
            UserDTO userDTO = userProfileService.getUserProfileDetails(userId, false);
            return new ApiResponseDTO<>(userDTO);

        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            throw new CustomException("An unexpected error occurred. Please try again later.", ApplicationErrorCode.GENERIC_ERROR);
        }
    }

    @GetMapping("/{userId}/info")
    public ApiResponseDTO<UserDTO> getOtherUserProfileDetails(@PathVariable("userId") UUID userId) {
        try {
            UserDTO userDTO = userProfileService.getUserProfileDetails(userId, true);
            return new ApiResponseDTO<>(userDTO);
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            throw new CustomException("An unexpected error occurred. Please try again later.", ApplicationErrorCode.GENERIC_ERROR);
        }
    }
}
