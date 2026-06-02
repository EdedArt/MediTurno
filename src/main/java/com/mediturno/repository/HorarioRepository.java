package com.mediturno.repository;

import com.mediturno.domain.enums.DiaSemana;
import com.mediturno.domain.model.Horario;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HorarioRepository extends MongoRepository<Horario, String> {
    List<Horario> findByMedicoId(String medicoId);
    List<Horario> findByMedicoIdAndDiaSemanaAndBloqueadoFalse(String medicoId, DiaSemana diaSemana);
}
