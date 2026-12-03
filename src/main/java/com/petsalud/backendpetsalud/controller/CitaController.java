package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Operation(summary = "Agendar una nueva cita", description = "Crea una cita asociando una mascota y un veterinario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cita agendada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o mascota/veterinario no encontrado")
    })
    @PostMapping
    public ResponseEntity<Cita> agendarCita(
            @Parameter(description = "ID de la mascota") @RequestParam Long mascotaId,
            @Parameter(description = "ID del veterinario") @RequestParam Long veterinarioId,
            @Parameter(description = "Fecha y hora en formato ISO 8601 (ej: 2026-12-15T10:30:00)") @RequestParam String fechaHora,
            @Parameter(description = "Motivo de la cita") @RequestParam String motivo) {

        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);
        return ResponseEntity.ok(nuevaCita);
    }

    @Operation(summary = "Obtener una cita por ID", description = "Retorna los detalles de una cita específica")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cita encontrada"),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Cita> obtenerCitaPorId(
            @Parameter(description = "ID de la cita") @PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar el estado de una cita", description = "Cambia el estado de una cita existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content)
    })
    @PutMapping("/{id}/estado")
    public ResponseEntity<Cita> actualizarEstadoCita(
            @Parameter(description = "ID de la cita") @PathVariable Long id,
            @Parameter(description = "Nuevo estado de la cita") @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(citaActualizada);
    }

    @Operation(summary = "Cancelar una cita", description = "Elimina una cita existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cita cancelada correctamente"),
            @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarCita(
            @Parameter(description = "ID de la cita a cancelar") @PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar citas por mascota", description = "Retorna todas las citas asociadas a una mascota")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    })
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<List<Cita>> listarCitasPorMascota(
            @Parameter(description = "ID de la mascota") @PathVariable Long mascotaId) {
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        return ResponseEntity.ok(citas);
    }

    @Operation(summary = "Listar citas por veterinario", description = "Retorna todas las citas asignadas a un veterinario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    })
    @GetMapping("/veterinario/{veterinarioId}")
    public ResponseEntity<List<Cita>> listarCitasPorVeterinario(
            @Parameter(description = "ID del veterinario") @PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        return ResponseEntity.ok(citas);
    }

    @Operation(summary = "Listar citas entre fechas", description = "Retorna las citas programadas en un rango de fechas")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    })
    @GetMapping("/entre-fechas")
    public ResponseEntity<List<Cita>> listarCitasEntreFechas(
            @Parameter(description = "Fecha de inicio (ISO 8601)") @RequestParam String inicio,
            @Parameter(description = "Fecha de fin (ISO 8601)") @RequestParam String fin) {
        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);
        List<Cita> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed);
        return ResponseEntity.ok(citas);
    }
}