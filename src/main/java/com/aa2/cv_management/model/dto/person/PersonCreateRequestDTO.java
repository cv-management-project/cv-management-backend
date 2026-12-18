package com.aa2.cv_management.model.dto.person;

import static com.aa2.cv_management.model.dto.ValidationRules.PASSWORD_MIN_LENGTH;
import static com.aa2.cv_management.model.dto.ValidationRules.PASSWORD_MIN_MESSAGE;
import static com.aa2.cv_management.model.dto.ValidationRules.PASSWORD_REQUIRED_MESSAGE;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonCreateRequestDTO extends PersonRequestDTO {

    @NotBlank(message = PASSWORD_REQUIRED_MESSAGE)
    @Size(min = PASSWORD_MIN_LENGTH, message = PASSWORD_MIN_MESSAGE)
    private String password;

    public void setPassword(String password) {
        this.password = password == null || password.isBlank() ? null : password;
    }
}
