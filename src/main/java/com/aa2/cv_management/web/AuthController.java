package com.aa2.cv_management.web;

import com.aa2.cv_management.config.OpenApiConfig;
import com.aa2.cv_management.model.dto.auth.ChangePasswordRequestDTO;
import com.aa2.cv_management.model.dto.auth.LoginRequestDTO;
import com.aa2.cv_management.model.dto.auth.LoginResponseDTO;
import com.aa2.cv_management.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentification", description = "Connexion, déconnexion et remplacement du mot de passe provisoire")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Se connecter et obtenir un jeton JWT")
    @ApiResponse(responseCode = "200", description = "Connexion réussie.")
    @ApiResponse(responseCode = "401", description = "Email ou mot de passe incorrect.")
    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
        return authService.login(request);
    }

    @Operation(summary = "Remplacer le mot de passe provisoire",
            description = "Obligatoire à la première connexion d'une personne ajoutée par cooptation. "
                    + "Renvoie un nouveau jeton.")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @PostMapping("/change-password")
    public LoginResponseDTO changePassword(@Valid @RequestBody ChangePasswordRequestDTO request,
                                           @AuthenticationPrincipal Jwt jwt) {
        return authService.changePassword(Long.valueOf(jwt.getSubject()), request);
    }

    @Operation(summary = "Se déconnecter",
            description = "Révoque le jeton utilisé : il ne peut plus servir, même avant son expiration.")
    @ApiResponse(responseCode = "204", description = "Déconnexion réussie.")
    @ApiResponse(responseCode = "401", description = "Jeton absent, expiré ou déjà révoqué.")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal Jwt jwt) {
        authService.logout(jwt.getId(), jwt.getExpiresAt());
        return ResponseEntity.noContent().build();
    }
}
