package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpedienteMedicoServiceImplTest {

    @Mock
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ExpedienteMedicoServiceImpl expedienteMedicoService;

    private Mascota mascota;
    private Usuario veterinario;
    private ExpedienteMedico registro;

    @BeforeEach
    void setUp() {
        mascota = new Mascota();
        mascota.setId(1L);
        mascota.setNombre("Popo");

        veterinario = new Usuario();
        veterinario.setId(2L);
        veterinario.setNombre("Dr. Pepe");

        registro = new ExpedienteMedico();
        registro.setDiagnostico("Resfriado");
        registro.setTratamiento("Reposo");
        registro.setDescripcion("Control de rutina");
    }

    @Test
    void agregarRegistro_true() {
        // Arrange
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(expedienteMedicoRepository.save(any(ExpedienteMedico.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ExpedienteMedico resultado = expedienteMedicoService.agregarRegistro(1L, 2L, registro);

        // Assert
        assertNotNull(resultado);
        assertEquals(mascota, resultado.getMascota());
        assertEquals(veterinario, resultado.getVeterinario());
        assertNotNull(resultado.getFecha());
        verify(expedienteMedicoRepository).save(registro);
    }

    @Test
    void agregarRegistro_mascotaFalse() {
        // Arrange
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> expedienteMedicoService.agregarRegistro(99L, 2L, registro));

        assertEquals("Mascota no encontrada", exception.getMessage());
        verify(expedienteMedicoRepository, never()).save(any());
    }

    @Test
    void agregarRegistro_vetFalse() {
        // Arrange
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> expedienteMedicoService.agregarRegistro(1L, 99L, registro));

        assertEquals("Veterinario no encontrado", exception.getMessage());
        verify(expedienteMedicoRepository, never()).save(any());
    }
}