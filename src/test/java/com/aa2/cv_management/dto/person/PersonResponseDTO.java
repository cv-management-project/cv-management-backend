package com.aa2.cv_management.dto.person;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class PersonResponseDTO {

    private Long id;
    private String lastName;
    private String firstName;
    private String email;
    private String website;
    private LocalDate birthDate;
}