package com.aa2.cv_management.model.dto.auth;

import static com.aa2.cv_management.model.dto.ValidationRules.EMAIL_MESSAGE;
import static com.aa2.cv_management.model.dto.ValidationRules.EMAIL_PATTERN;
import static com.aa2.cv_management.model.dto.ValidationRules.EMAIL_REQUIRED_MESSAGE;

import com.aa2.cv_management.model.dto.TextNormalizer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDTO {

    @NotBlank(message = EMAIL_REQUIRED_MESSAGE)
    @Email(regexp = EMAIL_PATTERN, message = EMAIL_MESSAGE)
    private String email;

    @NotBlank
    private String password;

    public void setEmail(String email) {
        this.email = TextNormalizer.email(email);
    }
}
