package com.aa2.cv_management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aa2.cv_management.dao.PersonRepository;
import com.aa2.cv_management.exception.ForbiddenOperationException;
import com.aa2.cv_management.exception.InvalidCredentialsException;
import com.aa2.cv_management.exception.InvalidFieldException;
import com.aa2.cv_management.model.dto.auth.ChangePasswordRequestDTO;
import com.aa2.cv_management.model.dto.auth.LoginRequestDTO;
import com.aa2.cv_management.model.dto.auth.LoginResponseDTO;
import com.aa2.cv_management.model.entity.Person;
import com.aa2.cv_management.security.JwtService;
import com.aa2.cv_management.security.TokenBlacklistService;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @InjectMocks
    private AuthService authService;

    @Test
    void login_returnsTokenWhenCredentialsAreValid() {
        Person person = createPerson(7L, "jane@example.com", "encoded-password");
        when(personRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(person));
        when(passwordEncoder.matches("plain-password", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken(person)).thenReturn("jwt-token");
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);

        LoginResponseDTO response = authService.login(createRequest("jane@example.com", "plain-password"));

        assertEquals("jwt-token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(3600L, response.getExpiresIn());
        assertEquals(7L, response.getPersonId());
        assertFalse(response.isMustChangePassword());
    }

    @Test
    void login_throwsWhenEmailIsUnknown() {
        when(personRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(createRequest("unknown@example.com", "plain-password")));

        verify(jwtService, never()).generateToken(any(Person.class));
    }

    @Test
    void login_throwsWhenPasswordIsWrong() {
        Person person = createPerson(7L, "jane@example.com", "encoded-password");
        when(personRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(person));
        when(passwordEncoder.matches("wrong-password", "encoded-password")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(createRequest("jane@example.com", "wrong-password")));

        verify(jwtService, never()).generateToken(any(Person.class));
    }

    @Test
    void changePassword_rejectsWrongProvisionalPassword() {
        givenProvisionalAccount();
        when(passwordEncoder.matches("wrong-password", "encoded-provisional")).thenReturn(false);

        assertFieldError("currentPassword", changeRequest("wrong-password", "new-password", "new-password"));
    }

    @Test
    void changePassword_rejectsNewPasswordEqualToProvisionalPassword() {
        givenProvisionalAccount();
        when(passwordEncoder.matches("provisional", "encoded-provisional")).thenReturn(true);

        assertFieldError("newPassword", changeRequest("provisional", "provisional", "provisional"));
    }

    @Test
    void changePassword_rejectsDifferentConfirmation() {
        givenProvisionalAccount();
        when(passwordEncoder.matches("provisional", "encoded-provisional")).thenReturn(true);
        when(passwordEncoder.matches("new-password", "encoded-provisional")).thenReturn(false);

        assertFieldError("confirmPassword", changeRequest("provisional", "new-password", "other-password"));
    }

    @Test
    void changePassword_isRefusedWhenPasswordWasAlreadyChanged() {
        Person person = createPerson(7L, "jane@example.com", "encoded-password");
        when(personRepository.findById(7L)).thenReturn(Optional.of(person));

        assertThrows(ForbiddenOperationException.class,
                () -> authService.changePassword(7L, changeRequest("password", "new-password", "new-password")));

        verify(personRepository, never()).replaceProvisionalPassword(anyLong(), anyString());
    }

    @Test
    void changePassword_isRefusedWhenAnotherRequestChangedItFirst() {
        givenProvisionalAccount();
        when(passwordEncoder.matches("provisional", "encoded-provisional")).thenReturn(true);
        when(passwordEncoder.matches("new-password", "encoded-provisional")).thenReturn(false);
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-new");
        when(personRepository.replaceProvisionalPassword(7L, "encoded-new")).thenReturn(0);

        assertThrows(ForbiddenOperationException.class,
                () -> authService.changePassword(7L, changeRequest("provisional", "new-password", "new-password")));

        verify(jwtService, never()).generateToken(any(Person.class));
    }

    private void givenProvisionalAccount() {
        Person person = createPerson(7L, "jane@example.com", "encoded-provisional");
        person.setMustChangePassword(true);
        when(personRepository.findById(7L)).thenReturn(Optional.of(person));
    }

    private void assertFieldError(String field, ChangePasswordRequestDTO request) {
        InvalidFieldException exception = assertThrows(InvalidFieldException.class,
                () -> authService.changePassword(7L, request));

        assertEquals(field, exception.getField());
        verify(personRepository, never()).replaceProvisionalPassword(anyLong(), anyString());
    }

    @Test
    void logout_revokesTheToken() {
        Instant expiresAt = Instant.now().plusSeconds(3600);

        authService.logout("token-id", expiresAt);

        verify(tokenBlacklistService).revoke("token-id", expiresAt);
    }

    private ChangePasswordRequestDTO changeRequest(String currentPassword, String newPassword,
                                                   String confirmPassword) {
        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
        request.setCurrentPassword(currentPassword);
        request.setNewPassword(newPassword);
        request.setConfirmPassword(confirmPassword);
        return request;
    }

    private LoginRequestDTO createRequest(String email, String password) {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }

    private Person createPerson(Long id, String email, String password) {
        Person person = new Person();
        person.setId(id);
        person.setEmail(email);
        person.setPassword(password);
        return person;
    }
}
