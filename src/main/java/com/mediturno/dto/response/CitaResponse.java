package com.mediturno.dto.response;

import com.mediturno.domain.enums.EstadoCita;
import com.mediturno.domain.enums.TipoCita;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CitaResponse {
    private String id;
    private String pacienteId;
    private String pacienteNombre;
    private String medicoId;
    private String medicoNombre;
    private String consultorioId;
    private String consultorioNombre;
    private LocalDateTime fechaHora;
    private EstadoCita estado;
    private TipoCita tipo;
    private String motivo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
