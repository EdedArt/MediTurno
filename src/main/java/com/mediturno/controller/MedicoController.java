package com.mediturno.controller;

import com.mediturno.domain.enums.Rol;
import com.mediturno.domain.model.Usuario;
import com.mediturno.dto.response.CitaResponse;
import com.mediturno.service.CitaService;
import com.mediturno.service.HorarioService;
import com.mediturno.service.MedicoService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/medicos")
@RequiredArgsConstructor
public class MedicoController {

    private final MedicoService medicoService;
    private final HorarioService horarioService;
    private final CitaService citaService;

    @GetMapping
    public ResponseEntity<List<Usuario>> listarMedicos(
            @RequestParam(required = false) String especialidad
    ) {
        List<Usuario> medicos = medicoService.listarMedicos(especialidad);
        return ResponseEntity.ok(medicos);
    }

    @GetMapping("/{id}/disponibilidad")
    public ResponseEntity<List<String>> obtenerDisponibilidad(
            @PathVariable String id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        List<LocalDateTime> slots = horarioService.slotsDisponibles(id, fecha);
        List<String> isoSlots = slots.stream()
                .map(LocalDateTime::toString)
                .toList();
        return ResponseEntity.ok(isoSlots);
    }

    @GetMapping("/{id}/agenda")
    public ResponseEntity<List<CitaResponse>> obtenerAgenda(
            @PathVariable String id,
            @AuthenticationPrincipal Usuario usuario
    ) {
        // Validar permisos: solo el propio médico asignado o ADMIN
        if (usuario.getRol() != Rol.ADMIN && (usuario.getRol() != Rol.MEDICO || !usuario.getId().equals(id))) {
            throw new AccessDeniedException("No tiene permisos para acceder a este recurso");
        }

        List<CitaResponse> agenda = citaService.obtenerAgendaMedico(id);
        return ResponseEntity.ok(agenda);
    }
}
