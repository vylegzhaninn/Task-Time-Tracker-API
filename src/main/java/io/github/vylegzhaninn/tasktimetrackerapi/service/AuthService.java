package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.mapper.AuthDtoMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.LoginRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.RegisterRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.RegisterResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.User;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.UserMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final AuthDtoMapper authDtoMapper;

    public RegisterResponseDto register(RegisterRequestDto request) {
        User existingUser = userMapper.findByUsername(request.username());
        if (existingUser != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Пользователь с таким именем уже существует");
        }

        User user = User.builder()
            .username(request.username())
            .passwordHash(passwordEncoder.encode(request.password()))
            .build();

        userMapper.insert(user);

        String token = jwtProvider.generateToken(user.getUsername());
        return authDtoMapper.toRegisterResponseDto(user, token);
    }

    public RegisterResponseDto login(LoginRequestDto request) {
        User user = userMapper.findByUsername(request.username());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Неверное имя пользователя или пароль");
        }

        String token = jwtProvider.generateToken(user.getUsername());
        return authDtoMapper.toRegisterResponseDto(user, token);
    }
}

