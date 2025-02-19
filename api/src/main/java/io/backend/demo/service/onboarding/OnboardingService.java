package io.backend.demo.service.onboarding;

import org.springframework.stereotype.Service;
import io.backend.demo.model.dto.onboarding.OnboardingDTO;
import io.backend.demo.utils.enums.Gender;
import io.backend.demo.utils.enums.Nationality;
import io.backend.demo.utils.enums.profile.PreferredLanguage;
import io.backend.demo.utils.enums.profile.UserEducationType;
import io.backend.demo.utils.enums.profile.UserGen;
import io.backend.demo.utils.enums.profile.UserHobbies;
import io.backend.demo.utils.enums.profile.UserInterests;
import io.backend.demo.utils.enums.profile.UserProfession;
import io.backend.demo.utils.enums.profile.UserSkills;

import java.util.Arrays;

@Service
public class OnboardingService {

    public OnboardingDTO getOnboardingEnums() {
        return OnboardingDTO.builder()
                .preferredLanguages(Arrays.asList(PreferredLanguage.values()))
                .educationTypes(Arrays.asList(UserEducationType.values()))
                .userGen(Arrays.asList(UserGen.values()))
                .userHobbies(Arrays.asList(UserHobbies.values()))
                .userInterests(Arrays.asList(UserInterests.values()))
                .userProfessions(Arrays.asList(UserProfession.values()))
                .userSkills(Arrays.asList(UserSkills.values()))
                .genders(Arrays.asList(Gender.values()))
                .userNationality(Arrays.asList(Nationality.values()))
                .build();
    }
}
