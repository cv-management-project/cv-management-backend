package com.aa2.cv_management.dto.activity;

import com.aa2.cv_management.enums.Nature;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class ActivityResponseDTO {

    private Long id;

    private Integer year;

    private Nature nature;

    private String title;

    private String description;

    private String website;
}
