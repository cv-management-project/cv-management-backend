package com.aa2.cv_management.service;

import com.aa2.cv_management.dto.auth.LoginRequestDTO;
import com.aa2.cv_management.dto.auth.LoginResponseDTO;
import com.aa2.cv_management.entity.Person;
import com.aa2.cv_management.exception.InvalidCredentialsException;
import com.aa2.cv_management.repository.PersonRepository;
import com.aa2.cv_management.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponseDTO login(LoginRequestDTO request) {
        Person person = personRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), person.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(person);
        return new LoginResponseDTO(token, "Bearer", jwtService.getExpirationSeconds(), person.getId());
    }
}
