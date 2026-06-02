package com.mediturno.controller;

import com.mediturno.domain.enums.EstadoCita;
import com.mediturno.domain.enums.Rol;
import com.mediturno.domain.model.Consultorio;
import com.mediturno.domain.model.Usuario;
import com.mediturno.dto.response.CitaResponse;
import com.mediturno.exception.ResourceNotFoundException;
import com.mediturno.repository.UsuarioRepository;
import com.mediturno.service.CitaService;
import com.mediturno.service.ConsultorioService;
import com.mediturno.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UsuarioRepository usuarioRepository;
    private final CitaService citaService;
    private final ConsultorioService consultorioService;
    private final ReporteService reporteService;

    // --- GESTIÓN DE USUARIOS ---

    @GetMapping("/usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        return ResponseEntity.ok(usuarioRepository.findAll());
    }

    @PatchMapping("/usuarios/{id}/rol")
    public ResponseEntity<Usuario> cambiarRol(
            @PathVariable String id,
            @RequestParam Rol rol
    ) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
        usuario.setRol(rol);
        return ResponseEntity.ok(usuarioRepository.save(usuario));
    }

    @PatchMapping("/usuarios/{id}/estado")
    public ResponseEntity<Usuario> cambiarEstadoUsuario(
            @PathVariable String id,
            @RequestParam boolean activo
    ) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
        usuario.setActivo(activo);
        return ResponseEntity.ok(usuarioRepository.save(usuario));
    }

    // --- GESTIÓN DE CITAS ---

    @GetMapping("/citas")
    public ResponseEntity<List<CitaResponse>> listarCitas(
            @RequestParam(required = false) EstadoCita estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        List<CitaResponse> citas = citaService.listarTodas(estado, fecha);
        return ResponseEntity.ok(citas);
    }

    // --- GESTIÓN DE CONSULTORIOS ---

    @GetMapping("/consultorios")
    public ResponseEntity<List<Consultorio>> listarConsultorios() {
        return ResponseEntity.ok(consultorioService.listarTodos());
    }

    @PostMapping("/consultorios")
    public ResponseEntity<Consultorio> crearConsultorio(@RequestBody Consultorio consultorio) {
        return ResponseEntity.ok(consultorioService.guardar(consultorio));
    }

    @PatchMapping("/consultorios/{id}/estado")
    public ResponseEntity<Consultorio> cambiarEstadoConsultorio(
            @PathVariable String id,
            @RequestParam boolean activo
    ) {
        Consultorio consultorio = consultorioService.cambiarEstado(id, activo);
        return ResponseEntity.ok(consultorio);
    }

    // --- REPORTES ---

    @GetMapping("/reportes/inasistencias")
    public ResponseEntity<Map<String, Object>> obtenerReporteInasistencias() {
        return ResponseEntity.ok(reporteService.obtenerTasaInasistencias());
    }

    @GetMapping("/reportes/citas-por-estado")
    public ResponseEntity<Map<EstadoCita, Long>> obtenerReporteCitasPorEstado() {
        return ResponseEntity.ok(reporteService.obtenerCitasPorEstado());
    }

    @GetMapping("/reportes/medicos-demanda")
    public ResponseEntity<List<Map<String, Object>>> obtenerReporteMedicosMasDemandados() {
        return ResponseEntity.ok(reporteService.obtenerMedicosMasDemandados());
    }
}
