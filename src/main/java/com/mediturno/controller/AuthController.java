package com.mediturno.controller;

import com.mediturno.domain.model.Usuario;
import com.mediturno.dto.request.CambiarPasswordRequest;
import com.mediturno.dto.request.LoginRequest;
import com.mediturno.dto.request.RegistroRequest;
import com.mediturno.dto.response.AuthResponse;
import com.mediturno.dto.response.UsuarioResponse;
import com.mediturno.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registro(@Valid @RequestBody RegistroRequest request) {
        AuthResponse response = authService.registro(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> getMe(@AuthenticationPrincipal Usuario usuario) {
        UsuarioResponse response = UsuarioResponse.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .rol(usuario.getRol())
                .especialidad(usuario.getEspecialidad())
                .activo(usuario.isActivo())
                .createdAt(usuario.getCreatedAt())
                .updatedAt(usuario.getUpdatedAt())
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/cambiar-password")
    public ResponseEntity<Map<String, String>> cambiarPassword(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody CambiarPasswordRequest request
    ) {
        authService.cambiarPassword(usuario.getEmail(), request);
        Map<String, String> response = new HashMap<>();
        response.put("mensaje", "Contraseña cambiada exitosamente");
        return ResponseEntity.ok(response);
    }
}
