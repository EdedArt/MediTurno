package com.mediturno.service;

import com.mediturno.domain.enums.EstadoCita;
import com.mediturno.domain.model.Cita;
import com.mediturno.domain.model.Usuario;
import com.mediturno.repository.CitaRepository;
import com.mediturno.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final CitaRepository citaRepository;
    private final UsuarioRepository usuarioRepository;

    public Map<String, Object> obtenerTasaInasistencias() {
        List<Cita> todas = citaRepository.findAll();
        long total = todas.size();
        long inasistencias = todas.stream()
                .filter(c -> c.getEstado() == EstadoCita.INASISTENCIA)
                .count();

        double tasa = total > 0 ? ((double) inasistencias / total) * 100 : 0.0;

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalCitas", total);
        report.put("inasistencias", inasistencias);
        report.put("tasaInasistenciaPorcentaje", Math.round(tasa * 100.0) / 100.0);
        return report;
    }

    public Map<EstadoCita, Long> obtenerCitasPorEstado() {
        List<Cita> todas = citaRepository.findAll();
        Map<EstadoCita, Long> grouped = todas.stream()
                .collect(Collectors.groupingBy(Cita::getEstado, Collectors.counting()));

        // Asegurar que todos los estados aparezcan en el resultado, incluso con 0
        for (EstadoCita estado : EstadoCita.values()) {
            grouped.putIfAbsent(estado, 0L);
        }

        return grouped;
    }

    public List<Map<String, Object>> obtenerMedicosMasDemandados() {
        List<Cita> todas = citaRepository.findAll();
        
        // Agrupar por medicoId y contar
        Map<String, Long> demandByMedico = todas.stream()
                .filter(c -> c.getMedicoId() != null)
                .collect(Collectors.groupingBy(Cita::getMedicoId, Collectors.counting()));

        List<Map<String, Object>> ranking = new ArrayList<>();

        demandByMedico.forEach((medicoId, count) -> {
            Usuario medico = usuarioRepository.findById(medicoId).orElse(null);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("medicoId", medicoId);
            item.put("medicoNombre", medico != null ? medico.getNombre() : "Médico Desconocido");
            item.put("especialidad", medico != null ? medico.getEspecialidad() : "N/A");
            item.put("totalCitas", count);
            ranking.add(item);
        });

        // Ordenar de forma descendente por totalCitas
        ranking.sort((m1, m2) -> Long.compare((Long) m2.get("totalCitas"), (Long) m1.get("totalCitas")));

        return ranking;
    }
}
