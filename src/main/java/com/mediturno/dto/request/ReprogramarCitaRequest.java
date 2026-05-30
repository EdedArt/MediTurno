package com.mediturno.dto.request;

import jakarta.validation.constraints.Future;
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
public class ReprogramarCitaRequest {

    @NotNull(message = "La nueva fecha y hora es obligatoria")
    @Future(message = "La cita debe ser reprogramada en una fecha futura")
    private LocalDateTime nuevaFechaHora;
}
