package com.mediturno.service;

import com.mediturno.domain.model.Consultorio;
import com.mediturno.exception.ResourceNotFoundException;
import com.mediturno.repository.ConsultorioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConsultorioService {

    private final ConsultorioRepository consultorioRepository;

    public List<Consultorio> listarTodos() {
        return consultorioRepository.findAll();
    }

    public List<Consultorio> listarActivos() {
        return consultorioRepository.findByActivoTrue();
    }

    public Consultorio cambiarEstado(String id, boolean activo) {
        Consultorio consultorio = consultorioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consultorio no encontrado con ID: " + id));
        consultorio.setActivo(activo);
        return consultorioRepository.save(consultorio);
    }
    
    public Consultorio guardar(Consultorio consultorio) {
        return consultorioRepository.save(consultorio);
    }
}
