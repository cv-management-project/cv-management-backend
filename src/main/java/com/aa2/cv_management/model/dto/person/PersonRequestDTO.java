package com.aa2.cv_management.model.dto.person;

import static com.aa2.cv_management.model.dto.ValidationRules.EMAIL_MESSAGE;
import static com.aa2.cv_management.model.dto.ValidationRules.EMAIL_PATTERN;
import static com.aa2.cv_management.model.dto.ValidationRules.EMAIL_REQUIRED_MESSAGE;
import static com.aa2.cv_management.model.dto.ValidationRules.WEBSITE_MAX_LENGTH;
import static com.aa2.cv_management.model.dto.ValidationRules.WEBSITE_MESSAGE;
import static com.aa2.cv_management.model.dto.ValidationRules.WEBSITE_PATTERN;

import com.aa2.cv_management.model.dto.TextNormalizer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonRequestDTO {

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères.")
    private String lastName;

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères.")
    private String firstName;

    @NotBlank(message = EMAIL_REQUIRED_MESSAGE)
    @Email(regexp = EMAIL_PATTERN, message = EMAIL_MESSAGE)
    @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères.")
    private String email;

    @Size(max = WEBSITE_MAX_LENGTH, message = "L'adresse web ne doit pas dépasser 255 caractères.")
    @Pattern(regexp = WEBSITE_PATTERN, message = WEBSITE_MESSAGE)
    private String website;

    @NotNull(message = "La date de naissance est obligatoire.")
    @Past(message = "La date de naissance doit être dans le passé.")
    private LocalDate birthDate;

    public void setLastName(String lastName) {
        this.lastName = TextNormalizer.trim(lastName);
    }

    public void setFirstName(String firstName) {
        this.firstName = TextNormalizer.trim(firstName);
    }

    public void setEmail(String email) {
        this.email = TextNormalizer.email(email);
    }
}
