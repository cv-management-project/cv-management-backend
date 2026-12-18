package com.aa2.cv_management.service;

import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.exception.AccountNotFoundException;
import com.aa2.cv_management.exception.ForbiddenOperationException;
import com.aa2.cv_management.exception.InvalidCredentialsException;
import com.aa2.cv_management.exception.InvalidFieldException;
import com.aa2.cv_management.model.dto.ValidationRules;
import com.aa2.cv_management.model.dto.auth.ChangePasswordRequestDTO;
import com.aa2.cv_management.model.dto.auth.LoginRequestDTO;
import com.aa2.cv_management.model.dto.auth.LoginResponseDTO;
import com.aa2.cv_management.model.entity.Person;
import com.aa2.cv_management.security.JwtService;
import com.aa2.cv_management.security.TokenBlacklistService;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Connexion et déconnexion des personnes, et remplacement du mot de passe provisoire.
 * Les jetons portent la marque {@link JwtService#PASSWORD_CHANGE_CLAIM} tant que ce remplacement n'est pas fait.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private static final String PASSWORD_ALREADY_CHANGED = "The provisional password has already been changed.";

    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;

    public LoginResponseDTO login(LoginRequestDTO request) {
        Person person = personRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), person.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return toLoginResponse(person);
    }

    /**
     * Remplace le mot de passe provisoire choisi lors de la cooptation.
     * <p>
     * La mise à jour passe par {@link PersonRepository#replaceProvisionalPassword} : si deux demandes
     * arrivent en même temps, une seule peut réussir. Un nouveau jeton, sans marque, est renvoyé ;
     * les anciens jetons restent marqués et ne donnent donc plus accès à rien.
     *
     * @throws ForbiddenOperationException si le mot de passe a déjà été remplacé
     * @throws InvalidFieldException       si un champ ne respecte pas les règles, avec le nom du champ concerné
     */
    @Transactional
    public LoginResponseDTO changePassword(Long personId, ChangePasswordRequestDTO request) {
        Person person = personRepository.findById(personId)
                .orElseThrow(AccountNotFoundException::new);

        if (!person.isMustChangePassword()) {
            throw new ForbiddenOperationException(PASSWORD_ALREADY_CHANGED);
        }
        if (!passwordEncoder.matches(request.getCurrentPassword(), person.getPassword())) {
            throw new InvalidFieldException("currentPassword", "Le mot de passe provisoire est incorrect.");
        }
        if (ValidationRules.isPasswordTooLong(request.getNewPassword())) {
            throw new InvalidFieldException("newPassword", ValidationRules.PASSWORD_MAX_MESSAGE);
        }
        if (passwordEncoder.matches(request.getNewPassword(), person.getPassword())) {
            throw new InvalidFieldException("newPassword",
                    "Le nouveau mot de passe doit être différent du mot de passe provisoire.");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new InvalidFieldException("confirmPassword", "Les deux mots de passe ne correspondent pas.");
        }

        String encodedPassword = passwordEncoder.encode(request.getNewPassword());
        if (personRepository.replaceProvisionalPassword(personId, encodedPassword) == 0) {
            throw new ForbiddenOperationException(PASSWORD_ALREADY_CHANGED);
        }

        Person updatedPerson = personRepository.findById(personId)
                .orElseThrow(AccountNotFoundException::new);
        return toLoginResponse(updatedPerson);
    }

    public void logout(String tokenId, Instant expiresAt) {
        tokenBlacklistService.revoke(tokenId, expiresAt);
    }

    private LoginResponseDTO toLoginResponse(Person person) {
        String token = jwtService.generateToken(person);
        return new LoginResponseDTO(token, "Bearer", jwtService.getExpirationSeconds(), person.getId(),
                person.isMustChangePassword());
    }
}
