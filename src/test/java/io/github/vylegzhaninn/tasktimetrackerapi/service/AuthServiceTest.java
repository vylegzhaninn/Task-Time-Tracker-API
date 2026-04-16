package io.github.vylegzhaninn.tasktimetrackerapi.service;

import io.github.vylegzhaninn.tasktimetrackerapi.mapper.AuthDtoMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.RegisterRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.RegisterResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.request.LoginRequestDto;
import io.github.vylegzhaninn.tasktimetrackerapi.model.entity.User;
import io.github.vylegzhaninn.tasktimetrackerapi.repository.UserMapper;
import io.github.vylegzhaninn.tasktimetrackerapi.security.JwtProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtProvider jwtProvider;

    @Mock
    private AuthDtoMapper authDtoMapper;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterUserAndReturnToken() {
        RegisterRequestDto request = new RegisterRequestDto("new_user", "strongPassword123");

        when(userMapper.findByUsername("new_user")).thenReturn(null);
        when(passwordEncoder.encode("strongPassword123")).thenReturn("encoded-password");
        when(jwtProvider.generateToken("new_user")).thenReturn("jwt-token");
        when(authDtoMapper.toRegisterResponseDto(any(User.class), eq("jwt-token")))
            .thenReturn(new RegisterResponseDto(11L, "new_user", "jwt-token"));
        doAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(11L);
            return 1;
        }).when(userMapper).insert(any(User.class));

        RegisterResponseDto response = authService.register(request);

        assertThat(response.id()).isEqualTo(11L);
        assertThat(response.username()).isEqualTo("new_user");
        assertThat(response.token()).isEqualTo("jwt-token");
        verify(userMapper).insert(any(User.class));
    }

    @Test
    void shouldThrowConflictWhenUsernameAlreadyExists() {
        RegisterRequestDto request = new RegisterRequestDto("existing", "strongPassword123");
        when(userMapper.findByUsername("existing")).thenReturn(User.builder().id(1L).username("existing").build());

        assertThatThrownBy(() -> authService.register(request))
            .isInstanceOf(ResponseStatusException.class)
            .satisfies(ex -> {
                ResponseStatusException rse = (ResponseStatusException) ex;
                assertThat(rse.getStatusCode().value()).isEqualTo(HttpStatus.CONFLICT.value());
                assertThat(rse.getReason()).isEqualTo("Пользователь с таким именем уже существует");
            });
    }

    @Test
    void shouldLoginAndReturnNewToken() {
        LoginRequestDto request = new LoginRequestDto("existing", "strongPassword123");
        User existingUser = User.builder()
            .id(1L)
            .username("existing")
            .passwordHash("encoded-password")
            .build();

        when(userMapper.findByUsername("existing")).thenReturn(existingUser);
        when(passwordEncoder.matches("strongPassword123", "encoded-password")).thenReturn(true);
        when(jwtProvider.generateToken("existing")).thenReturn("new-jwt-token");
        when(authDtoMapper.toRegisterResponseDto(existingUser, "new-jwt-token"))
            .thenReturn(new RegisterResponseDto(1L, "existing", "new-jwt-token"));

        RegisterResponseDto response = authService.login(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.username()).isEqualTo("existing");
        assertThat(response.token()).isEqualTo("new-jwt-token");
    }

    @Test
    void shouldThrowUnauthorizedWhenPasswordIsInvalid() {
        LoginRequestDto request = new LoginRequestDto("existing", "wrongPassword");
        User existingUser = User.builder()
            .id(1L)
            .username("existing")
            .passwordHash("encoded-password")
            .build();

        when(userMapper.findByUsername("existing")).thenReturn(existingUser);
        when(passwordEncoder.matches("wrongPassword", "encoded-password")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
            .isInstanceOf(ResponseStatusException.class)
            .satisfies(ex -> {
                ResponseStatusException rse = (ResponseStatusException) ex;
                assertThat(rse.getStatusCode().value()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
                assertThat(rse.getReason()).isEqualTo("Неверное имя пользователя или пароль");
            });
    }
}

