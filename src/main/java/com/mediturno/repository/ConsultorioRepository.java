package com.mediturno.repository;

import com.mediturno.domain.model.Consultorio;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsultorioRepository extends MongoRepository<Consultorio, String> {
    List<Consultorio> findByActivoTrue();
    boolean existsByIdAndActivoTrue(String id);
}
