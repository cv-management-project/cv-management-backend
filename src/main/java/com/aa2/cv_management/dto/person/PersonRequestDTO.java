package com.aa2.cv_management.dto.person;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter

public class PersonRequestDTO {

    @NotBlank
    @Size(max = 100)
    private String lastName;

    @NotBlank
    @Size(max = 100)
    private String firstName;

    @NotBlank
    @Email
    @Size(max = 150)
    private String email;

    private String website;

    @NotNull
    @Past
    private LocalDate birthDate;

    @NotBlank
    @Size(min = 8)
    private String password;
    // Getters and setters
}
