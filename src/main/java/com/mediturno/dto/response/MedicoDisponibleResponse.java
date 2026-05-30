package com.mediturno.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicoDisponibleResponse {
    private String medicoId;
    private String medicoNombre;
    private List<LocalTime> horasDisponibles;
}
