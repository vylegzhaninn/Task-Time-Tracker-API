package io.github.vylegzhaninn.tasktimetrackerapi.controller;

import io.github.vylegzhaninn.tasktimetrackerapi.model.dto.response.RegisterResponseDto;
import io.github.vylegzhaninn.tasktimetrackerapi.security.JwtAuthenticationFilter;
import io.github.vylegzhaninn.tasktimetrackerapi.security.JwtProvider;
import io.github.vylegzhaninn.tasktimetrackerapi.security.SecurityConfig;
import io.github.vylegzhaninn.tasktimetrackerapi.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class AuthControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtProvider jwtProvider;

    @Test
    void shouldRegisterUserAndReturnCreated() throws Exception {
        when(authService.register(any())).thenReturn(new RegisterResponseDto(7L, "new_user", "jwt-token"));

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "username": "new_user",
                          "password": "strongPassword123"
                        }
                        """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(7))
            .andExpect(jsonPath("$.username").value("new_user"))
            .andExpect(jsonPath("$.token").value("jwt-token"));
    }

    @Test
    void shouldReturnValidationErrorWhenPayloadInvalid() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "username": "ab",
                          "password": "123"
                        }
                        """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void shouldLoginAndReturnToken() throws Exception {
        when(authService.login(any())).thenReturn(new RegisterResponseDto(7L, "new_user", "jwt-token"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "username": "new_user",
                          "password": "strongPassword123"
                        }
                        """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(7))
            .andExpect(jsonPath("$.username").value("new_user"))
            .andExpect(jsonPath("$.token").value("jwt-token"));
    }

    @Test
    void shouldReturnValidationErrorWhenLoginPayloadInvalid() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "username": "ab",
                          "password": "123"
                        }
                        """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("Validation failed"));
    }
}

