package com.mediturno.domain.model;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("consultorios")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Consultorio {

    @Id
    private String id;

    private String nombre;

    private String ubicacion;

    @Builder.Default
    private boolean activo = true;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
