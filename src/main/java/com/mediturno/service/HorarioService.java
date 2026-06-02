package com.mediturno.service;

import com.mediturno.domain.enums.DiaSemana;
import com.mediturno.domain.enums.EstadoCita;
import com.mediturno.domain.enums.Rol;
import com.mediturno.domain.model.Horario;
import com.mediturno.dto.request.HorarioRequest;
import com.mediturno.exception.BusinessRuleException;
import com.mediturno.exception.ResourceNotFoundException;
import com.mediturno.repository.CitaRepository;
import com.mediturno.repository.HorarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HorarioService {

    private final HorarioRepository horarioRepository;
    private final CitaRepository citaRepository;

    public Horario crear(HorarioRequest req, String medicoId) {
        // Validar que horaInicio sea anterior a horaFin
        if (req.getHoraInicio().isAfter(req.getHoraFin()) || req.getHoraInicio().equals(req.getHoraFin())) {
            throw new BusinessRuleException("La hora de inicio debe ser anterior a la hora de fin.");
        }

        Horario horario = Horario.builder()
                .medicoId(medicoId)
                .diaSemana(req.getDiaSemana())
                .horaInicio(req.getHoraInicio())
                .horaFin(req.getHoraFin())
                .duracionMinutos(req.getDuracionMinutos())
                .bloqueado(false)
                .build();

        return horarioRepository.save(horario);
    }

    public Horario actualizar(String id, HorarioRequest req, String medicoId) {
        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Horario no encontrado con ID: " + id));

        if (!horario.getMedicoId().equals(medicoId)) {
            throw new BusinessRuleException("No tienes permiso para modificar este horario.");
        }

        if (req.getHoraInicio().isAfter(req.getHoraFin()) || req.getHoraInicio().equals(req.getHoraFin())) {
            throw new BusinessRuleException("La hora de inicio debe ser anterior a la hora de fin.");
        }

        horario.setDiaSemana(req.getDiaSemana());
        horario.setHoraInicio(req.getHoraInicio());
        horario.setHoraFin(req.getHoraFin());
        horario.setDuracionMinutos(req.getDuracionMinutos());

        return horarioRepository.save(horario);
    }

    public Horario bloquear(String id, String medicoId) {
        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Horario no encontrado con ID: " + id));

        if (!horario.getMedicoId().equals(medicoId)) {
            throw new BusinessRuleException("No tienes permiso para bloquear este horario.");
        }

        horario.setBloqueado(!horario.isBloqueado()); // Alternar estado de bloqueo
        return horarioRepository.save(horario);
    }

    public void eliminar(String id, String medicoId, Rol rol) {
        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Horario no encontrado con ID: " + id));

        if (rol != Rol.ADMIN && !horario.getMedicoId().equals(medicoId)) {
            throw new BusinessRuleException("No tienes permiso para eliminar este horario.");
        }

        horarioRepository.delete(horario);
    }

    public List<Horario> verHorariosMedico(String medicoId) {
        return horarioRepository.findByMedicoId(medicoId);
    }

    public List<LocalDateTime> slotsDisponibles(String medicoId, LocalDate fecha) {
        DiaSemana diaSemana = fromDayOfWeek(fecha.getDayOfWeek());
        List<Horario> bloques = horarioRepository.findByMedicoIdAndDiaSemanaAndBloqueadoFalse(medicoId, diaSemana);
        List<LocalDateTime> slotsDisponibles = new ArrayList<>();

        LocalDateTime ahora = LocalDateTime.now();

        for (Horario bloque : bloques) {
            LocalTime inicio = bloque.getHoraInicio();
            LocalTime fin = bloque.getHoraFin();
            int duracion = bloque.getDuracionMinutos();

            LocalTime tiempoActual = inicio;
            while (tiempoActual.plusMinutes(duracion).isBefore(fin) || tiempoActual.plusMinutes(duracion).equals(fin)) {
                LocalDateTime slotDateTime = LocalDateTime.of(fecha, tiempoActual);

                // Solo agregar si el slot es futuro en relación a "ahora"
                if (slotDateTime.isAfter(ahora)) {
                    boolean conflicto = citaRepository.existsByMedicoIdAndFechaHoraAndEstadoNot(
                            medicoId, slotDateTime, EstadoCita.CANCELADA);

                    if (!conflicto) {
                        slotsDisponibles.add(slotDateTime);
                    }
                }

                tiempoActual = tiempoActual.plusMinutes(duracion);
            }
        }

        return slotsDisponibles;
    }

    private DiaSemana fromDayOfWeek(DayOfWeek dayOfWeek) {
        switch (dayOfWeek) {
            case MONDAY: return DiaSemana.LUNES;
            case TUESDAY: return DiaSemana.MARTES;
            case WEDNESDAY: return DiaSemana.MIERCOLES;
            case THURSDAY: return DiaSemana.JUEVES;
            case FRIDAY: return DiaSemana.VIERNES;
            case SATURDAY: return DiaSemana.SABADO;
            case SUNDAY: return DiaSemana.DOMINGO;
            default: throw new IllegalArgumentException("Día de la semana no válido");
        }
    }
}
