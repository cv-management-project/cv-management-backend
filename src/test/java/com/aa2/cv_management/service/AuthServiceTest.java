package com.aa2.cv_management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aa2.cv_management.dto.auth.LoginRequestDTO;
import com.aa2.cv_management.dto.auth.LoginResponseDTO;
import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.exception.InvalidCredentialsException;
import com.aa2.cv_management.repository.PersonRepository;
import com.aa2.cv_management.security.JwtService;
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
