package com.aa2.cv_management.dto.activity;

import com.aa2.cv_management.enums.Nature;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class ActivityRequestDTO {
    @NotNull
    @Min(1900)
    @Max(2026)
    private Integer year;

    @NotNull
    private Nature nature;

    @NotBlank
    @Size(max=150)
    private String title;

    @Size(max=2000)
    private String description;

    @Size(max=255)
    private String website;


}
