package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MascotaServiceImplTest {

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private MascotaServiceImpl mascotaService;

    private Usuario propietario;
    private Mascota mascota;

    @BeforeEach
    void setUp() {
        propietario = new Usuario();
        propietario.setId(1L);
        propietario.setNombre("Álvaro Álvarez");

        mascota = new Mascota();
        mascota.setNombre("Popo");
        mascota.setEspecie("Perro");
        mascota.setRaza("Mestizo");
        mascota.setFechaNacimiento(LocalDate.of(2020, 5, 10));
        mascota.setSexo("Macho");
    }

    @Test
    void registrarMascota_true() {
        // Arrange
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(propietario));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Mascota resultado = mascotaService.registrarMascota(mascota, 1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(propietario, resultado.getPropietario());
        verify(mascotaRepository).save(mascota);
    }

    @Test
    void registrarMascota_false() {
        // Arrange
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mascotaService.registrarMascota(mascota, 99L));

        assertEquals("Propietario no encontrado", exception.getMessage());
        verify(mascotaRepository, never()).save(any());
    }

    @Test
    void actualizarMascota_true() {
        // Arrange
        Long id = 1L;
        Mascota mascotaExistente = new Mascota();
        mascotaExistente.setId(id);
        mascotaExistente.setNombre("Nombre Antiguo");

        Mascota datosNuevos = new Mascota();
        datosNuevos.setNombre("Popo Actualizado");
        datosNuevos.setEspecie("Perro");
        datosNuevos.setRaza("Labrador");
        datosNuevos.setFechaNacimiento(LocalDate.of(2021, 1, 1));
        datosNuevos.setSexo("Macho");

        when(mascotaRepository.findById(id)).thenReturn(Optional.of(mascotaExistente));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Mascota resultado = mascotaService.actualizarMascota(id, datosNuevos);

        // Assert
        assertEquals("Popo Actualizado", resultado.getNombre());
        assertEquals("Labrador", resultado.getRaza());
        verify(mascotaRepository).save(mascotaExistente);
    }

    @Test
    void actualizarMascota_false() {
        // Arrange
        Long id = 99L;
        when(mascotaRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mascotaService.actualizarMascota(id, new Mascota()));

        assertEquals("Mascota no encontrada", exception.getMessage());
        verify(mascotaRepository, never()).save(any());
    }
}