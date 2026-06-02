package com.mediturno.domain.model;

import com.mediturno.domain.enums.DiaSemana;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Document("horarios")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Horario {

    @Id
    private String id;

    private String medicoId;

    private DiaSemana diaSemana;

    private LocalTime horaInicio;

    private LocalTime horaFin;

    private int duracionMinutos;

    @Builder.Default
    private boolean bloqueado = false;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
