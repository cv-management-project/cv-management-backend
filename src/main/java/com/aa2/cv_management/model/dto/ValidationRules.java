package com.aa2.cv_management.model.dto;

import java.nio.charset.StandardCharsets;

public final class ValidationRules {

    public static final String WEBSITE_PATTERN =
            "^https?://([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}(:\\d+)?([/?#]\\S*)?$";

    public static final String WEBSITE_MESSAGE =
            "L'adresse web doit commencer par http:// ou https:// et contenir un nom de domaine valide.";

    public static final int WEBSITE_MAX_LENGTH = 255;

    public static final String EMAIL_PATTERN = "[^\\s@]+@[^\\s@]+\\.[^\\s@]+";

    public static final String EMAIL_REQUIRED_MESSAGE = "L'email est obligatoire.";

    public static final String EMAIL_MESSAGE = "Veuillez saisir un email valide, par exemple nom@exemple.com.";

    public static final int PASSWORD_MIN_LENGTH = 8;

    public static final int PASSWORD_MAX_BYTES = 72;

    public static final String PASSWORD_REQUIRED_MESSAGE = "Le mot de passe est obligatoire.";

    public static final String PASSWORD_MIN_MESSAGE = "Le mot de passe doit contenir au moins 8 caractères.";

    public static final String PASSWORD_MAX_MESSAGE =
            "Le mot de passe est trop long (72 octets maximum, un caractère accentué compte pour 2).";

    public static final int YEAR_MIN = 1900;

    public static final String INTEGER_MESSAGE = "La valeur doit être un nombre entier.";

    private ValidationRules() {
    }

    /**
     * BCrypt n'utilise que les 72 premiers octets d'un mot de passe ;
     * un caractère accentué en occupe 2 en UTF-8.
     */
    public static boolean isPasswordTooLong(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > PASSWORD_MAX_BYTES;
    }
}
