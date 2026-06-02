package com.mediturno.service;

import com.mediturno.domain.enums.Rol;
import com.mediturno.domain.model.Usuario;
import com.mediturno.exception.ResourceNotFoundException;
import com.mediturno.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicoService {

    private final UsuarioRepository usuarioRepository;

    public List<Usuario> listarMedicos(String especialidad) {
        if (especialidad == null || especialidad.trim().isEmpty()) {
            return usuarioRepository.findByRolAndActivoTrue(Rol.MEDICO);
        }
        return usuarioRepository.findByRolAndEspecialidadIgnoreCaseAndActivoTrue(Rol.MEDICO, especialidad.trim());
    }

    public Usuario obtenerMedicoPorId(String id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Médico no encontrado con ID: " + id));
        if (usuario.getRol() != Rol.MEDICO) {
            throw new ResourceNotFoundException("El usuario con ID " + id + " no es un médico.");
        }
        return usuario;
    }
}
