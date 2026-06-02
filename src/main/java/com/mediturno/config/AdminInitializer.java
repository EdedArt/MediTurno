package com.mediturno.config;

import com.mediturno.domain.enums.Rol;
import com.mediturno.domain.model.Consultorio;
import com.mediturno.domain.model.Usuario;
import com.mediturno.repository.ConsultorioRepository;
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
    private final ConsultorioRepository consultorioRepository;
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

        if (consultorioRepository.count() == 0) {
            consultorioRepository.save(Consultorio.builder()
                    .id("C1")
                    .nombre("Consultorio 101")
                    .ubicacion("Piso 1, Ala Norte")
                    .activo(true)
                    .build());
            consultorioRepository.save(Consultorio.builder()
                    .id("C2")
                    .nombre("Consultorio 102")
                    .ubicacion("Piso 1, Ala Sur")
                    .activo(true)
                    .build());
            consultorioRepository.save(Consultorio.builder()
                    .id("C3")
                    .nombre("Consultorio 103")
                    .ubicacion("Piso 2, Consultorios Externos")
                    .activo(true)
                    .build());
            log.info("Consultorios por defecto inicializados (C1, C2, C3).");
        }
    }
}

