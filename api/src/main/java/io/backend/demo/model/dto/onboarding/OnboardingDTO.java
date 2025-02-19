package io.backend.demo.model.dto.onboarding;


import io.backend.demo.utils.enums.Gender;
import io.backend.demo.utils.enums.Nationality;
import io.backend.demo.utils.enums.profile.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OnboardingDTO {
    private List<PreferredLanguage> preferredLanguages;
    private List<UserEducationType> educationTypes;
    private List<UserGen> userGen;
    private List<UserHobbies> userHobbies;
    private List<UserInterests> userInterests;
    private List<UserProfession> userProfessions;
    private List<UserSkills> userSkills;
    private List<Gender> genders;
    private List<Nationality> userNationality;
}
