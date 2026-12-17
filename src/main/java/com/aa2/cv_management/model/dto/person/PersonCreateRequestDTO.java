package com.aa2.cv_management.model.dto.person;

import static com.aa2.cv_management.model.dto.ValidationRules.PASSWORD_MIN_LENGTH;
import static com.aa2.cv_management.model.dto.ValidationRules.PASSWORD_MIN_MESSAGE;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonCreateRequestDTO extends PersonRequestDTO {

    @Size(min = PASSWORD_MIN_LENGTH, message = PASSWORD_MIN_MESSAGE)
    private String password;
}
