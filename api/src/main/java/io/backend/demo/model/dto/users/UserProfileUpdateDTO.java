package io.backend.demo.model.dto.users;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.backend.demo.utils.enums.Gender;
import io.backend.demo.utils.enums.Nationality;
import io.backend.demo.utils.enums.profile.*;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.Map;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // Ignore null fields in JSON response
public class UserProfileUpdateDTO {

    @Size(min = 2, max = 50, message = "Full name must be between 2 and 50 characters")
    private String fullName;
    private String email;

    @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
    private String userName;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private Gender gender;
    private String phoneNumber;
    private UserProfession userProfession;
    private UserSkills userSkills;
    private UserHobbies userHobbies;
    private UserInterests userInterests;
    private UserAvailability userAvailability;
    private UserGen userGen;
    private PreferredLanguage preferredLanguage;
    private Boolean isUserAdult;
    private Boolean isEmailVerified;
    private Nationality nationality;
    private Map<UserEducationType, String> userEducation;
}