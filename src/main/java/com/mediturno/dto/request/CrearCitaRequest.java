package com.mediturno.dto.request;

import com.mediturno.domain.enums.TipoCita;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrearCitaRequest {

    @NotBlank(message = "El ID del paciente es obligatorio")
    private String pacienteId;

    @NotBlank(message = "El ID del médico es obligatorio")
    private String medicoId;

    @NotBlank(message = "El ID del consultorio es obligatorio")
    private String consultorioId;

    @NotNull(message = "La fecha y hora de la cita es obligatoria")
    @Future(message = "La cita debe ser programada en una fecha futura")
    private LocalDateTime fechaHora;

    @NotNull(message = "El tipo de cita es obligatorio")
    private TipoCita tipo;

    @NotBlank(message = "El motivo de la cita es obligatorio")
    private String motivo;
}
