package com.aa2.cv_management.model.dto.person;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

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
