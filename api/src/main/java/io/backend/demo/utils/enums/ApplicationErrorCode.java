package io.backend.demo.utils.enums;


import lombok.Getter;

@Getter
public enum ApplicationErrorCode {
    GENERIC_ERROR("0001" , "Generic Error"),
    UNAUTHORIZED_ERROR("0002" , "User is not authorised"),
    RESPONSE_PARSING_ERROR("0003" , "Error parsing response"),
    USER_NOT_FOUND("0004" , "User Not Found"),
    ACCOUNT_EXISTS_MANUAL("0005" , "Manual"),
    ACCOUNT_EXISTS_FACEBOOK("0006" , "Facebook"),
    ACCOUNT_EXISTS_GOOGLE("0007" , "Google"),
    INVALID_RESET_TOKEN("0008" , "Invalid Password Reset Token"),
    OTP_MISMATCH_ERROR("0010" , "Otp Mismatched"),
    PHONE_ALREADY_ATTACHED_ERROR("0010" , "Phone Otp Mismatched"),
    USER_NOT_ENROLLED_IN_EXAM("0010" , "User is not enrolled in segment"),
    REQUIRED_PARAMETER_MISSING_ERROR("0011" , "Required parameter missing"),
    INVALID_JWT_TOKEN("0012" , "Invalid or expired session"),
    USER_ALREADY_PRESENT("0013" , "User Already Present in system"),
    USERNAME_ALREADY_PRESENT("0014" , "Username Already Present in system"),
    EMAIL_ALREADY_PRESENT("0025", "Email Already Present in system"),
    PHONE_NUMBER_FORMATTED_ERROR("0028","Phone Number Formatted Error");

    ApplicationErrorCode(String code,String message) {
        this.code = code;
        this.message = message;
    }
    private final String code;
    private final String message;

}
