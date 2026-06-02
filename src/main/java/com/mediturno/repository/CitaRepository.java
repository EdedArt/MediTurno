package com.mediturno.repository;

import com.mediturno.domain.enums.EstadoCita;
import com.mediturno.domain.model.Cita;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepository extends MongoRepository<Cita, String> {
    boolean existsByMedicoIdAndFechaHoraAndEstadoNot(String medicoId, LocalDateTime fechaHora, EstadoCita estado);
    List<Cita> findByFechaHoraAndEstadoNot(LocalDateTime fechaHora, EstadoCita estado);
    List<Cita> findByPacienteId(String pacienteId);
    List<Cita> findByMedicoId(String medicoId);
    List<Cita> findByEstadoAndFechaHoraBefore(EstadoCita estado, LocalDateTime limite);
    List<Cita> findByEstadoAndFechaHoraBetween(EstadoCita estado, LocalDateTime desde, LocalDateTime hasta);
    List<Cita> findByEstado(EstadoCita estado);
}
