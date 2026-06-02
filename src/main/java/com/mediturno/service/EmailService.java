package com.mediturno.service;

import com.mediturno.domain.model.Cita;
import com.mediturno.dto.response.CitaResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    @Async
    public void enviarConfirmacion(String emailDestino, CitaResponse cita) {
        log.info("---------------- EMAIL ASÍNCRONO ENVIADO ----------------");
        log.info("Para: {}", emailDestino);
        log.info("Asunto: Confirmación de Cita Médica - MediTurno");
        log.info("Hola, tu cita ha sido agendada con éxito para el {}.", cita.getFechaHora());
        log.info("Médico: {} | Consultorio: {}", cita.getMedicoNombre(), cita.getConsultorioNombre());
        log.info("Tipo: {} | Motivo: {}", cita.getTipo(), cita.getMotivo());
        log.info("---------------------------------------------------------");
    }

    @Async
    public void enviarCancelacion(String emailDestino, CitaResponse cita) {
        log.info("---------------- EMAIL ASÍNCRONO ENVIADO ----------------");
        log.info("Para: {}", emailDestino);
        log.info("Asunto: Cancelación de Cita Médica - MediTurno");
        log.info("Hola, tu cita programada para el {} ha sido cancelada.", cita.getFechaHora());
        log.info("Médico: {} | Consultorio liberado.", cita.getMedicoNombre());
        log.info("---------------------------------------------------------");
    }

    @Async
    public void enviarReprogramacion(String emailDestino, CitaResponse cita) {
        log.info("---------------- EMAIL ASÍNCRONO ENVIADO ----------------");
        log.info("Para: {}", emailDestino);
        log.info("Asunto: Reprogramación de Cita Médica - MediTurno");
        log.info("Hola, tu cita ha sido reprogramada exitosamente.");
        log.info("Nueva fecha/hora: {}", cita.getFechaHora());
        log.info("Médico: {} | Consultorio: {}", cita.getMedicoNombre(), cita.getConsultorioNombre());
        log.info("---------------------------------------------------------");
    }

    @Async
    public void enviarRecordatorio(String emailDestino, Cita cita) {
        log.info("---------------- EMAIL ASÍNCRONO ENVIADO ----------------");
        log.info("Para: {}", emailDestino);
        log.info("Asunto: Recordatorio de Cita Médica - MediTurno");
        log.info("Hola, te recordamos que tienes una cita médica programada para mañana {}.", cita.getFechaHora());
        log.info("Médico ID: {} | Consultorio ID: {}", cita.getMedicoId(), cita.getConsultorioId());
        log.info("Por favor asista a tiempo. Tolerancia máxima de 20 minutos.");
        log.info("---------------------------------------------------------");
    }
}
