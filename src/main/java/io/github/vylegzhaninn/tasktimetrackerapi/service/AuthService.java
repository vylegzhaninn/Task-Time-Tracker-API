package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.mapper.AuthDtoMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.LoginRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.RegisterRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.AuthResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.User;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.UserMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final AuthDtoMapper authDtoMapper;

    public AuthResponseDto register(RegisterRequestDto request) {
        log.info("Registration requested for username={}", request.username());
        User existingUser = userMapper.findByUsername(request.username());
        if (existingUser != null) {
            log.warn("Registration rejected: username={} already exists", request.username());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Пользователь с таким именем уже существует");
        }

        User user = User.builder()
            .username(request.username())
            .passwordHash(passwordEncoder.encode(request.password()))
            .build();

        userMapper.insert(user);
        log.info("User registered successfully with id={} username={}", user.getId(), user.getUsername());

        String token = jwtProvider.generateToken(user.getUsername());
        return authDtoMapper.toRegisterResponseDto(user, token);
    }

    public AuthResponseDto login(LoginRequestDto request) {
        log.info("Login requested for username={}", request.username());
        User user = userMapper.findByUsername(request.username());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            log.warn("Login failed for username={}", request.username());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Неверное имя пользователя или пароль");
        }

        log.info("Login successful for username={}", user.getUsername());
        String token = jwtProvider.generateToken(user.getUsername());
        return authDtoMapper.toRegisterResponseDto(user, token);
    }
}

