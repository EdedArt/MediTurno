package com.mediturno.domain.model;

import com.mediturno.domain.enums.EstadoCita;
import com.mediturno.domain.enums.TipoCita;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("citas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cita {

    @Id
    private String id;

    private String pacienteId;

    private String medicoId;

    private String consultorioId;

    private LocalDateTime fechaHora;

    private EstadoCita estado;

    private TipoCita tipo;

    private String motivo;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
