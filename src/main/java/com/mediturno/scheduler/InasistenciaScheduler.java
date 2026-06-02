package com.mediturno.scheduler;

import com.mediturno.domain.enums.EstadoCita;
import com.mediturno.domain.model.Cita;
import com.mediturno.repository.CitaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class InasistenciaScheduler {

    private final CitaRepository citaRepository;

    @Scheduled(cron = "0 */15 * * * *") // Cada 15 minutos
    public void marcarInasistencias() {
        LocalDateTime limite = LocalDateTime.now(ZoneId.of("America/Bogota")).minusMinutes(20); // tolerancia 20 min
        List<Cita> vencidas = citaRepository.findByEstadoAndFechaHoraBefore(EstadoCita.ACTIVA, limite);
        
        vencidas.forEach(c -> {
            c.setEstado(EstadoCita.INASISTENCIA);
            citaRepository.save(c);
        });

        if (!vencidas.isEmpty()) {
            log.info("Inasistencias marcadas automáticamente: {}", vencidas.size());
        }
    }
}
