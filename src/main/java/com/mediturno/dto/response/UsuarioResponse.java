package com.mediturno.dto.response;

import com.mediturno.domain.enums.Rol;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponse {
    private String id;
    private String nombre;
    private String email;
    private Rol rol;
    private String especialidad;
    private boolean activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
