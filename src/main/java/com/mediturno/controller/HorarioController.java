package com.mediturno.controller;

import com.mediturno.domain.model.Horario;
import com.mediturno.domain.model.Usuario;
import com.mediturno.dto.request.HorarioRequest;
import com.mediturno.service.HorarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medico/horarios")
@RequiredArgsConstructor
public class HorarioController {

    private final HorarioService horarioService;

    @PostMapping
    public ResponseEntity<Horario> crearHorario(
            @Valid @RequestBody HorarioRequest req,
            @AuthenticationPrincipal Usuario usuario
    ) {
        // El ID del médico se toma del token de seguridad para mayor seguridad
        Horario horario = horarioService.crear(req, usuario.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(horario);
    }

    @GetMapping
    public ResponseEntity<List<Horario>> verHorariosConfigurados(@AuthenticationPrincipal Usuario usuario) {
        List<Horario> horarios = horarioService.verHorariosMedico(usuario.getId());
        return ResponseEntity.ok(horarios);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Horario> modificarHorario(
            @PathVariable String id,
            @Valid @RequestBody HorarioRequest req,
            @AuthenticationPrincipal Usuario usuario
    ) {
        Horario horario = horarioService.actualizar(id, req, usuario.getId());
        return ResponseEntity.ok(horario);
    }

    @PatchMapping("/{id}/bloquear")
    public ResponseEntity<Horario> bloquearHorario(
            @PathVariable String id,
            @AuthenticationPrincipal Usuario usuario
    ) {
        Horario horario = horarioService.bloquear(id, usuario.getId());
        return ResponseEntity.ok(horario);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarHorario(
            @PathVariable String id,
            @AuthenticationPrincipal Usuario usuario
    ) {
        horarioService.eliminar(id, usuario.getId(), usuario.getRol());
        return ResponseEntity.noContent().build();
    }
}
