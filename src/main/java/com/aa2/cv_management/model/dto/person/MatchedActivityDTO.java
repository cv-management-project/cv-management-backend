package com.aa2.cv_management.model.dto.person;

import com.aa2.cv_management.model.enums.Nature;

public record MatchedActivityDTO(String title, Nature nature, Integer year) {
}
