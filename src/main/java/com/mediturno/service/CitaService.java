package com.mediturno.service;

import com.mediturno.domain.enums.EstadoCita;
import com.mediturno.domain.enums.Rol;
import com.mediturno.domain.enums.TipoCita;
import com.mediturno.domain.model.Cita;
import com.mediturno.domain.model.Consultorio;
import com.mediturno.domain.model.Usuario;
import com.mediturno.dto.request.CrearCitaRequest;
import com.mediturno.dto.response.CitaResponse;
import com.mediturno.exception.BusinessRuleException;
import com.mediturno.exception.ResourceNotFoundException;
import com.mediturno.repository.CitaRepository;
import com.mediturno.repository.ConsultorioRepository;
import com.mediturno.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CitaService {

    private final CitaRepository citaRepository;
    private final ConsultorioRepository consultorioRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmailService emailService;

    public CitaResponse crearCita(CrearCitaRequest req, String pacienteId) {
        // REGLA 1 (CU03): fecha debe ser al menos 1 hora en el futuro
        if (req.getFechaHora().isBefore(LocalDateTime.now().plusHours(1))) {
            throw new BusinessRuleException("La cita debe agendarse con al menos 1 hora de anticipación.");
        }

        return agendarCitaInterno(req, pacienteId, TipoCita.REGULAR);
    }

    public CitaResponse crearCitaUrgencia(CrearCitaRequest req, String pacienteId) {
        // CU12: Cita urgente prioritaria (ignora la validación de 1 hora en el futuro)
        return agendarCitaInterno(req, pacienteId, TipoCita.URGENCIA);
    }

    private CitaResponse agendarCitaInterno(CrearCitaRequest req, String pacienteId, TipoCita tipo) {
        // Validar que el paciente existe
        Usuario paciente = usuarioRepository.findById(pacienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));

        // Validar que el médico existe
        Usuario medico = usuarioRepository.findById(req.getMedicoId())
                .orElseThrow(() -> new ResourceNotFoundException("Médico no encontrado"));

        if (medico.getRol() != Rol.MEDICO) {
            throw new BusinessRuleException("El ID del médico proporcionado no corresponde a un médico.");
        }

        // REGLA 2 (CU03): el médico no puede tener cita activa en ese slot
        boolean conflicto = citaRepository.existsByMedicoIdAndFechaHoraAndEstadoNot(
                req.getMedicoId(), req.getFechaHora(), EstadoCita.CANCELADA);
        if (conflicto) {
            throw new BusinessRuleException("El médico ya tiene una cita en ese horario.");
        }

        // REGLA 3 (CU11): asignar primer consultorio sin colisión
        List<String> ocupados = citaRepository
                .findByFechaHoraAndEstadoNot(req.getFechaHora(), EstadoCita.CANCELADA)
                .stream().map(Cita::getConsultorioId).toList();

        Consultorio consultorio = consultorioRepository.findByActivoTrue().stream()
                .filter(c -> !ocupados.contains(c.getId())).findFirst()
                .orElseThrow(() -> new BusinessRuleException("Sin consultorios disponibles en ese horario."));

        boolean existeConsultorio = consultorioRepository.existsByIdAndActivoTrue(consultorio.getId());
        if (!existeConsultorio) {
            throw new ResourceNotFoundException("El consultorio asignado automáticamente no existe o no está activo.");
        }

        Cita cita = Cita.builder()
                .pacienteId(pacienteId)
                .medicoId(req.getMedicoId())
                .consultorioId(consultorio.getId())
                .fechaHora(req.getFechaHora())
                .estado(EstadoCita.ACTIVA)
                .tipo(tipo)
                .motivo(req.getMotivo())
                .build();

        Cita guardada = citaRepository.save(cita);
        CitaResponse response = mapToResponse(guardada, paciente, medico, consultorio);

        // CU10: confirmación asíncrona por email
        emailService.enviarConfirmacion(paciente.getEmail(), response);

        return response;
    }

    public CitaResponse reprogramarCita(String id, LocalDateTime nuevaFechaHora, String pacienteId, Rol rol) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con ID: " + id));

        // CU04: Cambiar fecha/hora si hay disponibilidad
        // Validar permisos: solo el paciente propietario o ADMIN
        if (rol != Rol.ADMIN && !cita.getPacienteId().equals(pacienteId)) {
            throw new AccessDeniedException("No tiene permisos para acceder a este recurso");
        }

        if (cita.getEstado() != EstadoCita.ACTIVA) {
            throw new BusinessRuleException("Solo se pueden reprogramar citas que estén en estado ACTIVA.");
        }

        // REGLA 1 (CU04): fecha debe ser al menos 1 hora en el futuro
        if (nuevaFechaHora.isBefore(LocalDateTime.now().plusHours(1))) {
            throw new BusinessRuleException("La nueva fecha debe ser al menos con 1 hora de anticipación.");
        }

        // REGLA 2: conflicto del médico
        boolean conflicto = citaRepository.existsByMedicoIdAndFechaHoraAndEstadoNot(
                cita.getMedicoId(), nuevaFechaHora, EstadoCita.CANCELADA);
        if (conflicto) {
            throw new BusinessRuleException("El médico ya tiene una cita en ese horario.");
        }

        // REGLA 3 (CU11): asignar primer consultorio sin colisión
        List<String> ocupados = citaRepository
                .findByFechaHoraAndEstadoNot(nuevaFechaHora, EstadoCita.CANCELADA)
                .stream().map(Cita::getConsultorioId).toList();

        Consultorio consultorio = consultorioRepository.findByActivoTrue().stream()
                .filter(c -> !ocupados.contains(c.getId())).findFirst()
                .orElseThrow(() -> new BusinessRuleException("Sin consultorios disponibles en ese horario."));

        boolean existeConsultorio = consultorioRepository.existsByIdAndActivoTrue(consultorio.getId());
        if (!existeConsultorio) {
            throw new ResourceNotFoundException("El consultorio asignado automáticamente no existe o no está activo.");
        }

        cita.setFechaHora(nuevaFechaHora);
        cita.setConsultorioId(consultorio.getId());

        Cita guardada = citaRepository.save(cita);

        Usuario paciente = usuarioRepository.findById(cita.getPacienteId()).orElse(null);
        Usuario medico = usuarioRepository.findById(cita.getMedicoId()).orElse(null);
        CitaResponse response = mapToResponse(guardada, paciente, medico, consultorio);

        // Notificación de reprogramación
        if (paciente != null) {
            emailService.enviarReprogramacion(paciente.getEmail(), response);
        }

        return response;
    }

    public CitaResponse cancelarCita(String id, String pacienteId, Rol rol) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con ID: " + id));

        // CU05 / HU05.1: Cancelar cita y liberar consultorio
        // Validar permisos: solo el paciente propietario o ADMIN
        if (rol != Rol.ADMIN && !cita.getPacienteId().equals(pacienteId)) {
            throw new AccessDeniedException("No tiene permisos para acceder a este recurso");
        }

        if (cita.getEstado() == EstadoCita.CANCELADA) {
            throw new BusinessRuleException("La cita ya está cancelada.");
        }

        cita.setEstado(EstadoCita.CANCELADA);
        Cita guardada = citaRepository.save(cita);

        Usuario paciente = usuarioRepository.findById(cita.getPacienteId()).orElse(null);
        Usuario medico = usuarioRepository.findById(cita.getMedicoId()).orElse(null);
        Consultorio consultorio = consultorioRepository.findById(cita.getConsultorioId()).orElse(null);

        CitaResponse response = mapToResponse(guardada, paciente, medico, consultorio);

        // Notificación de cancelación
        if (paciente != null) {
            emailService.enviarCancelacion(paciente.getEmail(), response);
        }

        return response;
    }

    public CitaResponse completarCita(String id, String medicoId, Rol rol) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con ID: " + id));

        // Validar permisos: solo el médico asignado o ADMIN
        if (rol != Rol.ADMIN && !cita.getMedicoId().equals(medicoId)) {
            throw new AccessDeniedException("No tiene permisos para acceder a este recurso");
        }

        if (cita.getEstado() != EstadoCita.ACTIVA) {
            throw new BusinessRuleException("Solo se pueden completar citas que estén en estado ACTIVA.");
        }

        cita.setEstado(EstadoCita.COMPLETADA);
        Cita guardada = citaRepository.save(cita);

        Usuario paciente = usuarioRepository.findById(cita.getPacienteId()).orElse(null);
        Usuario medico = usuarioRepository.findById(cita.getMedicoId()).orElse(null);
        Consultorio consultorio = consultorioRepository.findById(cita.getConsultorioId()).orElse(null);

        return mapToResponse(guardada, paciente, medico, consultorio);
    }

    public CitaResponse obtenerCitaPorId(String id, String userId, Rol rol) {
        Cita cita = citaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con ID: " + id));

        // Validar permisos: Paciente propietario, Médico asignado, o ADMIN
        if (rol != Rol.ADMIN && !cita.getPacienteId().equals(userId) && !cita.getMedicoId().equals(userId)) {
            throw new AccessDeniedException("No tiene permisos para acceder a este recurso");
        }

        Usuario paciente = usuarioRepository.findById(cita.getPacienteId()).orElse(null);
        Usuario medico = usuarioRepository.findById(cita.getMedicoId()).orElse(null);
        Consultorio consultorio = consultorioRepository.findById(cita.getConsultorioId()).orElse(null);

        return mapToResponse(cita, paciente, medico, consultorio);
    }

    public List<CitaResponse> obtenerHistorialPaciente(String pacienteId) {
        return citaRepository.findByPacienteId(pacienteId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<CitaResponse> obtenerAgendaMedico(String medicoId) {
        return citaRepository.findByMedicoId(medicoId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<CitaResponse> listarTodas(EstadoCita estado, LocalDate fecha) {
        List<Cita> citas = citaRepository.findAll();

        if (estado != null) {
            citas = citas.stream()
                    .filter(c -> c.getEstado() == estado)
                    .collect(Collectors.toList());
        }

        if (fecha != null) {
            citas = citas.stream()
                    .filter(c -> c.getFechaHora().toLocalDate().equals(fecha))
                    .collect(Collectors.toList());
        }

        return citas.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private CitaResponse mapToResponse(Cita cita) {
        Usuario paciente = usuarioRepository.findById(cita.getPacienteId()).orElse(null);
        Usuario medico = usuarioRepository.findById(cita.getMedicoId()).orElse(null);
        Consultorio consultorio = consultorioRepository.findById(cita.getConsultorioId()).orElse(null);
        return mapToResponse(cita, paciente, medico, consultorio);
    }

    private CitaResponse mapToResponse(Cita cita, Usuario paciente, Usuario medico, Consultorio consultorio) {
        return CitaResponse.builder()
                .id(cita.getId())
                .pacienteId(cita.getPacienteId())
                .pacienteNombre(paciente != null ? paciente.getNombre() : "Paciente Desconocido")
                .medicoId(cita.getMedicoId())
                .medicoNombre(medico != null ? medico.getNombre() : "Médico Desconocido")
                .consultorioId(cita.getConsultorioId())
                .consultorioNombre(consultorio != null ? consultorio.getNombre() : "Consultorio Desconocido")
                .fechaHora(cita.getFechaHora())
                .estado(cita.getEstado())
                .tipo(cita.getTipo())
                .motivo(cita.getMotivo())
                .createdAt(cita.getCreatedAt())
                .updatedAt(cita.getUpdatedAt())
                .build();
    }
}
