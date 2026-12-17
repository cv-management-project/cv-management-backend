package com.aa2.cv_management.model.dto.activity;

import static com.aa2.cv_management.model.dto.ValidationRules.WEBSITE_MAX_LENGTH;
import static com.aa2.cv_management.model.dto.ValidationRules.WEBSITE_MESSAGE;
import static com.aa2.cv_management.model.dto.ValidationRules.WEBSITE_PATTERN;
import static com.aa2.cv_management.model.dto.ValidationRules.YEAR_MIN;

import com.aa2.cv_management.model.dto.TextNormalizer;
import com.aa2.cv_management.model.enums.Nature;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivityRequestDTO {

    public static final String YEAR_MESSAGE = "L'année doit être comprise entre 1900 et l'année en cours.";

    @NotNull(message = "L'année est obligatoire.")
    @Min(value = YEAR_MIN, message = YEAR_MESSAGE)
    private Integer year;

    @NotNull(message = "La nature est obligatoire.")
    private Nature nature;

    @NotBlank(message = "Le titre est obligatoire.")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères.")
    private String title;

    @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères.")
    private String description;

    @Size(max = WEBSITE_MAX_LENGTH, message = "L'adresse web ne doit pas dépasser 255 caractères.")
    @Pattern(regexp = WEBSITE_PATTERN, message = WEBSITE_MESSAGE)
    private String website;

    public void setTitle(String title) {
        this.title = TextNormalizer.trim(title);
    }
}
