package com.aa2.cv_management.dto;

public final class ValidationRules {

    public static final String WEBSITE_PATTERN =
            "^https?://([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}(:\\d+)?([/?#]\\S*)?$";

    public static final String WEBSITE_MESSAGE =
            "L'adresse web doit commencer par http:// ou https:// et contenir un nom de domaine valide.";

    public static final int WEBSITE_MAX_LENGTH = 255;

    public static final int PASSWORD_MIN_LENGTH = 8;

    public static final int PASSWORD_MAX_BYTES = 72;

    public static final int YEAR_MIN = 1900;

    private ValidationRules() {
    }
}
