package com.mediturno.repository;

import com.mediturno.domain.model.Consultorio;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConsultorioRepository extends MongoRepository<Consultorio, String> {
}
