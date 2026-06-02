package com.mediturno.repository;

import com.mediturno.domain.enums.Rol;
import com.mediturno.domain.model.Usuario;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends MongoRepository<Usuario, String> {
    Optional<Usuario> findByEmail(String email);
    List<Usuario> findByRolAndActivoTrue(Rol rol);
    List<Usuario> findByRolAndEspecialidadIgnoreCaseAndActivoTrue(Rol rol, String especialidad);
}
