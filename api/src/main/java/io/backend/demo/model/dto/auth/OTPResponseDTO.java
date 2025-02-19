package io.backend.demo.model.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class OTPResponseDTO {
    private Integer status;
    private Integer expiryInMinutes;
}
