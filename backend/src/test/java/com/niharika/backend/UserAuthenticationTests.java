package com.niharika.backend;

import com.niharika.backend.user.model.RegisterRequest;
import com.niharika.backend.user.model.Role;
import com.niharika.backend.user.repository.UserRepository;
import com.niharika.backend.user.service.UserAlreadyExistsException;
import com.niharika.backend.user.service.UserService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserAuthenticationTests {
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void clearUsers() {
        userRepository.deleteAll();
    }

    @Test
    void registrationPersistsNormalizedEmailHashedPasswordAndUserRole() {
        var response = userService.register(
                new RegisterRequest("Niharika Customer", "Customer@Example.com", "a-strong-password", true)
        );

        var storedUser = userRepository.findByEmail("customer@example.com").orElseThrow();

        assertThat(response.id()).isEqualTo(storedUser.getId());
        assertThat(response.email()).isEqualTo("customer@example.com");
        assertThat(response.role()).isEqualTo(Role.USER);
        assertThat(response.productUpdates()).isTrue();
        assertThat(storedUser.getPasswordHash()).isNotEqualTo("a-strong-password");
        assertThat(passwordEncoder.matches("a-strong-password", storedUser.getPasswordHash())).isTrue();
    }

    @Test
    void registeredUserCanAuthenticateAndDuplicateEmailIsRejectedCaseInsensitively() {
        userService.register(new RegisterRequest("Customer", "customer@example.com", "a-strong-password", false));

        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken("customer@example.com", "a-strong-password")
        );

        assertThat(authentication.isAuthenticated()).isTrue();
        assertThrows(
                UserAlreadyExistsException.class,
                () -> userService.register(
                        new RegisterRequest("Customer", "CUSTOMER@example.com", "another-password", false)
                )
        );
        assertThrows(
                BadCredentialsException.class,
                () -> authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken("customer@example.com", "wrong-password")
                )
        );
    }

    @Test
    void registrationLoginAndLogoutUseCsrfAndPersistedSession() throws Exception {
        MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();

        Cookie csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(csrfCookie);
        String csrfToken = csrfCookie.getValue();

        mockMvc.perform(post("/api/auth/register")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Session Customer",
                                  "email": "session@example.com",
                                  "password": "a-strong-password",
                                  "productUpdates": false,
                                  "role": "ADMIN"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "SESSION@example.com",
                                  "password": "a-strong-password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("session@example.com"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(session);

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("session@example.com"));

        mockMvc.perform(get("/api/users").session(session))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized());
    }
}
