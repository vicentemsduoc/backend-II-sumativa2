package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceImplTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaServiceImpl citaService;

    private Mascota mascota;
    private Usuario veterinario;
    private LocalDateTime fechaHora;

    @BeforeEach
    void setUp() {
        mascota = new Mascota();
        mascota.setId(1L);
        mascota.setNombre("Popo");

        veterinario = new Usuario();
        veterinario.setId(2L);
        veterinario.setNombre("Dr. Pepe");

        fechaHora = LocalDateTime.of(2026, 12, 1, 10, 0);
    }

    @Test
    void agendarCita_true() {
        // Arrange
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(citaRepository.save(any(Cita.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Cita resultado = citaService.agendarCita(1L, 2L, fechaHora, "Control anual");

        // Assert
        assertNotNull(resultado);
        assertEquals("Agendada", resultado.getEstado());
        assertEquals(mascota, resultado.getMascota());
        assertEquals(veterinario, resultado.getVeterinario());
        assertEquals(fechaHora, resultado.getFechaHora());
        assertEquals("Control anual", resultado.getMotivo());
        verify(citaRepository).save(any(Cita.class));
    }

    @Test
    void agendarCita_mascotaFalse() {
        // Arrange
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> citaService.agendarCita(99L, 2L, fechaHora, "Control"));

        assertEquals("Mascota no encontrada", exception.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    void agendarCita_vetFalse() {
        // Arrange
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> citaService.agendarCita(1L, 99L, fechaHora, "Control"));

        assertEquals("Veterinario no encontrado", exception.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    void actualizarEstadoCita_true() {
        // Arrange
        Long citaId = 1L;
        Cita citaExistente = Cita.builder()
                .id(citaId)
                .estado("Agendada")
                .mascota(mascota)
                .veterinario(veterinario)
                .fechaHora(fechaHora)
                .motivo("Control")
                .build();

        when(citaRepository.findById(citaId)).thenReturn(Optional.of(citaExistente));
        when(citaRepository.save(any(Cita.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Cita resultado = citaService.actualizarEstadoCita(citaId, "Completada");

        // Assert
        assertEquals("Completada", resultado.getEstado());
        verify(citaRepository).save(citaExistente);
    }

    @Test
    void actualizarEstadoCita_false() {
        // Arrange
        Long citaId = 99L;
        when(citaRepository.findById(citaId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> citaService.actualizarEstadoCita(citaId, "Cancelada"));

        assertEquals("Cita no encontrada", exception.getMessage());
        verify(citaRepository, never()).save(any());
    }
}