package com.mediturno.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediturno.domain.enums.Rol;
import com.mediturno.domain.model.Usuario;
import com.mediturno.dto.request.LoginRequest;
import com.mediturno.repository.UsuarioRepository;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.data.mongodb.uri=mongodb://localhost:27017/mock_db",
        "spring.profiles.active=dev"
})
@AutoConfigureMockMvc
public class SecurityAndAuthTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @MockBean
    private UsuarioRepository usuarioRepository;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private UserDetailsService userDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    private Usuario adminUser;
    private Usuario pacienteUser;

    @BeforeEach
    void setUp() {
        adminUser = Usuario.builder()
                .id("admin-id")
                .nombre("Admin Test")
                .email("admin@test.com")
                .password(passwordEncoder.encode("password123"))
                .rol(Rol.ADMIN)
                .activo(true)
                .build();

        pacienteUser = Usuario.builder()
                .id("paciente-id")
                .nombre("Paciente Test")
                .email("paciente@test.com")
                .password(passwordEncoder.encode("password123"))
                .rol(Rol.PACIENTE)
                .activo(true)
                .build();
    }

    // ----------------------------------------------------
    // TESTS DE JWT
    // ----------------------------------------------------

    @Test
    void testJwtGenerationAndExtraction() {
        String token = jwtService.generateToken(adminUser);
        assertNotNull(token);

        String username = jwtService.extractUsername(token);
        assertEquals("admin@test.com", username);

        String rol = jwtService.extractRol(token);
        assertEquals("ADMIN", rol);

        assertTrue(jwtService.validateToken(token, adminUser));
    }

    @Test
    void testJwtTampering() {
        String token = jwtService.generateToken(adminUser);
        String manipulatedToken = token.substring(0, token.lastIndexOf('.') + 1) + "signatureInvalida";

        assertThrows(SignatureException.class, () -> {
            jwtService.extractUsername(manipulatedToken);
        });
    }

    // ----------------------------------------------------
    // TESTS DE SEGURIDAD (401 y 403)
    // ----------------------------------------------------

    @Test
    void testUnauthenticatedAccessReturns401() throws Exception {
        // El filtro de seguridad debe interceptar rutas protegidas y retornar 401 si no hay token
        mockMvc.perform(get("/admin/test-route"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testAccessToAdminRouteWithPacienteTokenReturns403() throws Exception {
        String token = jwtService.generateToken(pacienteUser);

        when(userDetailsService.loadUserByUsername("paciente@test.com")).thenReturn(pacienteUser);
        when(usuarioRepository.findByEmail("paciente@test.com")).thenReturn(Optional.of(pacienteUser));

        mockMvc.perform(get("/admin/test-route")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAccessToAdminRouteWithAdminTokenReturns404() throws Exception {
        // Si el token de admin es válido, supera el filtro de seguridad pero retorna 404 porque la ruta de prueba no existe
        String token = jwtService.generateToken(adminUser);

        when(userDetailsService.loadUserByUsername("admin@test.com")).thenReturn(adminUser);
        when(usuarioRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(adminUser));

        mockMvc.perform(get("/admin/test-route")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    // ----------------------------------------------------
    // TESTS DE AUTH (Login y Registro)
    // ----------------------------------------------------

    @Test
    void testLoginSuccess() throws Exception {
        LoginRequest loginRequest = LoginRequest.builder()
                .email("admin@test.com")
                .password("password123")
                .build();

        when(usuarioRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(adminUser));
        when(authenticationManager.authenticate(any()))
                .thenReturn(new UsernamePasswordAuthenticationToken(adminUser, null, adminUser.getAuthorities()));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void testLoginFailure() throws Exception {
        LoginRequest loginRequest = LoginRequest.builder()
                .email("admin@test.com")
                .password("wrongpassword")
                .build();

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Credenciales incorrectas"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }
}
