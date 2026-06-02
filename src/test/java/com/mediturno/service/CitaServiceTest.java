package com.mediturno.service;

import com.mediturno.domain.enums.EstadoCita;
import com.mediturno.domain.enums.Rol;
import com.mediturno.domain.enums.TipoCita;
import com.mediturno.domain.model.Cita;
import com.mediturno.domain.model.Consultorio;
import com.mediturno.domain.model.Usuario;
import com.mediturno.dto.request.CrearCitaRequest;
import com.mediturno.dto.response.CitaResponse;
import com.mediturno.exception.ResourceNotFoundException;
import com.mediturno.repository.CitaRepository;
import com.mediturno.repository.ConsultorioRepository;
import com.mediturno.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CitaServiceTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private ConsultorioRepository consultorioRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private CitaService citaService;

    private Usuario paciente;
    private Usuario medico;
    private Consultorio consultorio;
    private CrearCitaRequest request;

    @BeforeEach
    void setUp() {
        paciente = Usuario.builder()
                .id("paciente-id")
                .nombre("Paciente Test")
                .email("paciente@test.com")
                .rol(Rol.PACIENTE)
                .activo(true)
                .build();

        medico = Usuario.builder()
                .id("medico-id")
                .nombre("Medico Test")
                .email("medico@test.com")
                .rol(Rol.MEDICO)
                .activo(true)
                .build();

        consultorio = Consultorio.builder()
                .id("consultorio-id")
                .nombre("Consultorio 101")
                .activo(true)
                .build();

        request = CrearCitaRequest.builder()
                .medicoId("medico-id")
                .fechaHora(LocalDateTime.now().plusHours(2))
                .motivo("Consulta general")
                .build();
    }

    @Test
    void testCrearCitaSuccess() {
        when(usuarioRepository.findById("paciente-id")).thenReturn(Optional.of(paciente));
        when(usuarioRepository.findById("medico-id")).thenReturn(Optional.of(medico));
        when(citaRepository.existsByMedicoIdAndFechaHoraAndEstadoNot(any(), any(), any())).thenReturn(false);
        when(citaRepository.findByFechaHoraAndEstadoNot(any(), any())).thenReturn(Collections.emptyList());
        when(consultorioRepository.findByActivoTrue()).thenReturn(Collections.singletonList(consultorio));
        when(consultorioRepository.existsByIdAndActivoTrue("consultorio-id")).thenReturn(true);

        Cita citaSaved = Cita.builder()
                .id("cita-id")
                .pacienteId("paciente-id")
                .medicoId("medico-id")
                .consultorioId("consultorio-id")
                .fechaHora(request.getFechaHora())
                .estado(EstadoCita.ACTIVA)
                .tipo(TipoCita.REGULAR)
                .motivo(request.getMotivo())
                .build();

        when(citaRepository.save(any(Cita.class))).thenReturn(citaSaved);

        CitaResponse response = citaService.crearCita(request, "paciente-id");

        assertNotNull(response);
        assertEquals("cita-id", response.getId());
        assertEquals("consultorio-id", response.getConsultorioId());
        verify(emailService, times(1)).enviarConfirmacion(eq("paciente@test.com"), any());
    }

    @Test
    void testCrearCitaConsultorioInexistenteOInactivoThrowsException() {
        when(usuarioRepository.findById("paciente-id")).thenReturn(Optional.of(paciente));
        when(usuarioRepository.findById("medico-id")).thenReturn(Optional.of(medico));
        when(citaRepository.existsByMedicoIdAndFechaHoraAndEstadoNot(any(), any(), any())).thenReturn(false);
        when(citaRepository.findByFechaHoraAndEstadoNot(any(), any())).thenReturn(Collections.emptyList());
        when(consultorioRepository.findByActivoTrue()).thenReturn(Collections.singletonList(consultorio));
        // Simular que la validación de integridad falla
        when(consultorioRepository.existsByIdAndActivoTrue("consultorio-id")).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            citaService.crearCita(request, "paciente-id");
        });

        assertEquals("El consultorio asignado automáticamente no existe o no está activo.", exception.getMessage());
        verify(citaRepository, never()).save(any());
        verify(emailService, never()).enviarConfirmacion(any(), any());
    }
}
