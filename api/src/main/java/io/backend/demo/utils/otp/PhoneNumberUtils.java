package io.backend.demo.utils.otp;


import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import lombok.experimental.UtilityClass;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.regex.Pattern;

@UtilityClass
public class PhoneNumberUtils {

    private static final PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
    private static final String E164_REGEX = "^\\+[1-9]\\d{6,14}$";
    private static final Pattern E164_PATTERN = Pattern.compile(E164_REGEX);
    private static final String NON_INDIA_PHONE_REGEX = "^\\+(?!91)\\d{1,3}\\d{6,14}$";
    private static final Pattern pattern = Pattern.compile(NON_INDIA_PHONE_REGEX);

    private static final Logger LOG = LoggerFactory.getLogger(PhoneNumberUtils.class);

    public static Optional<String> toE164(String phoneNumber, String defaultRegion) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return Optional.empty();
        }
        try {

            if(pattern.matcher(phoneNumber).matches()){
                return Optional.of(phoneNumber);
            }
            // Parse the phone number
            Phonenumber.PhoneNumber parsedNumber = phoneNumberUtil.parse(phoneNumber, defaultRegion);

            // Check if the phone number is valid
            if (phoneNumberUtil.isValidNumber(parsedNumber)) {
                // Format and return the number in E.164 format
                return Optional.of(phoneNumberUtil.format(parsedNumber, PhoneNumberUtil.PhoneNumberFormat.E164));
            } else {
                return Optional.empty();
            }
        } catch (NumberParseException e) {
            return Optional.empty();
        }
    }

    public boolean isE164Formatted(String phoneNumber) {
        return phoneNumber != null && E164_PATTERN.matcher(phoneNumber).matches();
    }
}