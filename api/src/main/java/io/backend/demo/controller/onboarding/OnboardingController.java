package io.backend.demo.controller.onboarding;

import io.backend.demo.model.api_response.ApiResponseDTO;
import io.backend.demo.model.dto.onboarding.OnboardingDTO;
import io.backend.demo.model.error.CustomException;
import io.backend.demo.service.onboarding.OnboardingService;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/users/onboarding")
public class OnboardingController {
    @Autowired
    private OnboardingService onboardingService;
    @GetMapping("/data")
    public ApiResponseDTO<OnboardingDTO> updateProfile() {
        try {
           OnboardingDTO onBoardData = onboardingService.getOnboardingEnums();
           return new ApiResponseDTO<>(onBoardData);
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            throw new CustomException("An unexpected error occurred. Please try again later.", ApplicationErrorCode.GENERIC_ERROR);
        }
    }
}
