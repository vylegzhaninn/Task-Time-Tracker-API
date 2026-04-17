package io.github.vylegzhaninn.tasktimetrackerapi.controller;

import io.github.vylegzhaninn.tasktimetrackerapi.exception.ApiErrorResponse;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.LoginRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.RegisterRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.AuthResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Регистрация, вход и получение JWT-токенов")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Регистрация пользователя", description = "Создает нового пользователя и возвращает JWT")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Пользователь зарегистрирован"),
        @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Пользователь уже существует",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public AuthResponseDto register(@Valid @RequestBody RegisterRequestDto request) {
        log.info("HTTP POST /api/auth/register username={}", request.username());
        return authService.register(request);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Вход пользователя", description = "Проверяет учетные данные и выдает новый JWT")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Успешная авторизация"),
        @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Неверные учетные данные",
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public AuthResponseDto login(@Valid @RequestBody LoginRequestDto request) {
        log.info("HTTP POST /api/auth/login username={}", request.username());
        return authService.login(request);
    }
}

