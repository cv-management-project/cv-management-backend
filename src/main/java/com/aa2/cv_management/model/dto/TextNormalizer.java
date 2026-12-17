package com.aa2.cv_management.model.dto;

import java.util.Locale;

public final class TextNormalizer {

    private TextNormalizer() {
    }

    public static String trim(String value) {
        return value == null ? null : value.trim();
    }

    public static String email(String value) {
        return value == null || value.isBlank() ? null : value.trim().toLowerCase(Locale.ROOT);
    }
}
