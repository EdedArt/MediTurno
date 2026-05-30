package com.mediturno.config;

import com.mediturno.domain.enums.Rol;
import com.mediturno.domain.model.Usuario;
import com.mediturno.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminInitializer {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @EventListener(ApplicationReadyEvent.class)
    public void initAdmin() {
        String adminEmail = "admin@mediturno.com";
        if (usuarioRepository.findByEmail(adminEmail).isEmpty()) {
            Usuario admin = Usuario.builder()
                    .nombre("Administrador Principal")
                    .email(adminEmail)
                    .password(passwordEncoder.encode("admin123"))
                    .rol(Rol.ADMIN)
                    .activo(true)
                    .build();
            usuarioRepository.save(admin);
            log.info("Usuario administrador inicial creado con correo: {} y contraseña por defecto: admin123", adminEmail);
        } else {
            log.info("El usuario administrador inicial {} ya existe.", adminEmail);
        }
    }
}
