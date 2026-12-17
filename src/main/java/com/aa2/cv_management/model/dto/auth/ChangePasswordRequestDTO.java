package com.aa2.cv_management.model.dto.auth;

import static com.aa2.cv_management.model.dto.ValidationRules.PASSWORD_MIN_LENGTH;
import static com.aa2.cv_management.model.dto.ValidationRules.PASSWORD_MIN_MESSAGE;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePasswordRequestDTO {

    @NotBlank(message = "Le mot de passe provisoire est obligatoire.")
    private String currentPassword;

    @NotBlank(message = "Le nouveau mot de passe est obligatoire.")
    @Size(min = PASSWORD_MIN_LENGTH, message = PASSWORD_MIN_MESSAGE)
    private String newPassword;

    @NotBlank(message = "La confirmation du mot de passe est obligatoire.")
    private String confirmPassword;
}
