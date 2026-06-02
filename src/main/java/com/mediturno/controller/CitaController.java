package com.mediturno.controller;

import com.mediturno.domain.model.Usuario;
import com.mediturno.dto.request.CrearCitaRequest;
import com.mediturno.dto.request.ReprogramarCitaRequest;
import com.mediturno.dto.response.CitaResponse;
import com.mediturno.service.CitaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/citas")
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citaService;

    @PostMapping
    public ResponseEntity<CitaResponse> crearCita(
            @Valid @RequestBody CrearCitaRequest req,
            @AuthenticationPrincipal Usuario usuario
    ) {
        // Si no se proporciona pacienteId, se asume el del usuario autenticado
        String pacienteId = req.getPacienteId() != null && !req.getPacienteId().trim().isEmpty()
                ? req.getPacienteId()
                : usuario.getId();

        CitaResponse response = citaService.crearCita(req, pacienteId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/urgencia")
    public ResponseEntity<CitaResponse> crearCitaUrgencia(
            @Valid @RequestBody CrearCitaRequest req,
            @AuthenticationPrincipal Usuario usuario
    ) {
        String pacienteId = req.getPacienteId() != null && !req.getPacienteId().trim().isEmpty()
                ? req.getPacienteId()
                : usuario.getId();

        CitaResponse response = citaService.crearCitaUrgencia(req, pacienteId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/mis-citas")
    public ResponseEntity<List<CitaResponse>> misCitas(@AuthenticationPrincipal Usuario usuario) {
        List<CitaResponse> response = citaService.obtenerHistorialPaciente(usuario.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CitaResponse> obtenerPorId(
            @PathVariable String id,
            @AuthenticationPrincipal Usuario usuario
    ) {
        CitaResponse response = citaService.obtenerCitaPorId(id, usuario.getId(), usuario.getRol());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/reprogramar")
    public ResponseEntity<CitaResponse> reprogramar(
            @PathVariable String id,
            @Valid @RequestBody ReprogramarCitaRequest req,
            @AuthenticationPrincipal Usuario usuario
    ) {
        CitaResponse response = citaService.reprogramarCita(id, req.getNuevaFechaHora(), usuario.getId(), usuario.getRol());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<CitaResponse> cancelar(
            @PathVariable String id,
            @AuthenticationPrincipal Usuario usuario
    ) {
        CitaResponse response = citaService.cancelarCita(id, usuario.getId(), usuario.getRol());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/completar")
    public ResponseEntity<CitaResponse> completar(
            @PathVariable String id,
            @AuthenticationPrincipal Usuario usuario
    ) {
        CitaResponse response = citaService.completarCita(id, usuario.getId(), usuario.getRol());
        return ResponseEntity.ok(response);
    }
}
