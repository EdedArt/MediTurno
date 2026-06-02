package com.mediturno.scheduler;

import com.mediturno.domain.enums.EstadoCita;
import com.mediturno.repository.CitaRepository;
import com.mediturno.repository.UsuarioRepository;
import com.mediturno.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
@RequiredArgsConstructor
@Slf4j
public class RecordatorioScheduler {

    private final CitaRepository citaRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmailService emailService;

    @Scheduled(cron = "0 0 * * * *") // Cada hora
    public void enviarRecordatorios() {
        LocalDateTime desde = LocalDateTime.now(ZoneId.of("America/Bogota")).plusHours(23);
        LocalDateTime hasta = LocalDateTime.now(ZoneId.of("America/Bogota")).plusHours(25);

        citaRepository.findByEstadoAndFechaHoraBetween(EstadoCita.ACTIVA, desde, hasta)
                .forEach(cita -> usuarioRepository.findById(cita.getPacienteId())
                        .ifPresent(p -> {
                            emailService.enviarRecordatorio(p.getEmail(), cita);
                            log.info("Recordatorio encolado para paciente: {} - Cita: {}", p.getEmail(), cita.getId());
                        }));
    }
}
