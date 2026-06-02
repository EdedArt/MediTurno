package com.mediturno.service;

import com.mediturno.domain.model.Usuario;
import com.mediturno.dto.request.CambiarPasswordRequest;
import com.mediturno.dto.request.LoginRequest;
import com.mediturno.dto.request.RegistroRequest;
import com.mediturno.dto.response.AuthResponse;
import com.mediturno.exception.BusinessRuleException;
import com.mediturno.exception.ResourceNotFoundException;
import com.mediturno.repository.UsuarioRepository;
import com.mediturno.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse registro(RegistroRequest request) {
        if (usuarioRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BusinessRuleException("El email ya está registrado");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .rol(request.getRol())
                .especialidad(request.getEspecialidad())
                .activo(true)
                .build();

        Usuario savedUser = usuarioRepository.save(usuario);
        String token = jwtService.generateToken(savedUser);

        return AuthResponse.builder()
                .token(token)
                .rol(savedUser.getRol())
                .nombre(savedUser.getNombre())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!usuario.isActivo()) {
            throw new BusinessRuleException("La cuenta de usuario está desactivada");
        }

        String token = jwtService.generateToken(usuario);

        return AuthResponse.builder()
                .token(token)
                .rol(usuario.getRol())
                .nombre(usuario.getNombre())
                .build();
    }

    public void cambiarPassword(String email, CambiarPasswordRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.getPasswordActual(), usuario.getPassword())) {
            throw new BusinessRuleException("La contraseña actual es incorrecta");
        }

        usuario.setPassword(passwordEncoder.encode(request.getNuevoPassword()));
        usuarioRepository.save(usuario);
    }
}
