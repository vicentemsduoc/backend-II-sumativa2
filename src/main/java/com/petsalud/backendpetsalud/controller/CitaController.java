package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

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
        public ResponseEntity<EntityModel<Cita>> agendarCita(
                        @Parameter(description = "ID de la mascota") @RequestParam Long mascotaId,
                        @Parameter(description = "ID del veterinario") @RequestParam Long veterinarioId,
                        @Parameter(description = "Fecha y hora en formato ISO 8601 (ej: 2026-12-15T10:30:00)") @RequestParam String fechaHora,
                        @Parameter(description = "Motivo de la cita") @RequestParam String motivo) {

                LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
                Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);

                EntityModel<Cita> recurso = EntityModel.of(nuevaCita);
                recurso.add(linkTo(methodOn(CitaController.class).obtenerCitaPorId(nuevaCita.getId())).withSelfRel());
                recurso.add(linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId))
                                .withRel("citas-de-la-mascota"));
                recurso.add(linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinarioId))
                                .withRel("citas-del-veterinario"));
                return ResponseEntity.ok(recurso);
        }

        @Operation(summary = "Obtener una cita por ID", description = "Retorna los detalles de una cita específica")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Cita encontrada"),
                        @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content)
        })
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(
                        @Parameter(description = "ID de la cita") @PathVariable Long id) {
                return citaService.obtenerCitaPorId(id)
                                .map(cita -> {
                                        EntityModel<Cita> recurso = EntityModel.of(cita);
                                        recurso.add(linkTo(methodOn(CitaController.class).obtenerCitaPorId(id))
                                                        .withSelfRel());

                                        if (cita.getMascota() != null) {
                                                recurso.add(linkTo(methodOn(MascotaController.class)
                                                                .obtenerMascotaPorId(cita.getMascota().getId()))
                                                                .withRel("mascota"));
                                                recurso.add(linkTo(methodOn(CitaController.class)
                                                                .listarCitasPorMascota(cita.getMascota().getId()))
                                                                .withRel("citas-de-la-mascota"));
                                        }

                                        if (cita.getVeterinario() != null) {
                                                recurso.add(linkTo(methodOn(UsuarioController.class)
                                                                .obtenerUsuarioPorId(cita.getVeterinario().getId()))
                                                                .withRel("veterinario"));
                                                recurso.add(linkTo(methodOn(CitaController.class)
                                                                .listarCitasPorVeterinario(
                                                                                cita.getVeterinario().getId()))
                                                                .withRel("citas-del-veterinario"));
                                        }

                                        return ResponseEntity.ok(recurso);
                                })
                                .orElse(ResponseEntity.notFound().build());
        }

        @Operation(summary = "Actualizar el estado de una cita", description = "Cambia el estado de una cita existente")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Cita no encontrada", content = @Content)
        })
        @PutMapping("/{id}/estado")
        public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(
                        @Parameter(description = "ID de la cita") @PathVariable Long id,
                        @Parameter(description = "Nuevo estado de la cita") @RequestParam String estado) {
                Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
                EntityModel<Cita> recurso = EntityModel.of(citaActualizada);
                recurso.add(linkTo(methodOn(CitaController.class).obtenerCitaPorId(id)).withSelfRel());
                return ResponseEntity.ok(recurso);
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
        public CollectionModel<EntityModel<Cita>> listarCitasPorMascota(
                        @Parameter(description = "ID de la mascota") @PathVariable Long mascotaId) {
                List<EntityModel<Cita>> citas = citaService.listarCitasPorMascota(mascotaId).stream()
                                .map(cita -> {
                                        EntityModel<Cita> recurso = EntityModel.of(cita);
                                        recurso.add(linkTo(
                                                        methodOn(CitaController.class).obtenerCitaPorId(cita.getId()))
                                                        .withSelfRel());
                                        return recurso;
                                })
                                .collect(Collectors.toList());

                return CollectionModel.of(citas,
                                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withSelfRel());
        }

        @Operation(summary = "Listar citas por veterinario", description = "Retorna todas las citas asignadas a un veterinario")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
        })
        @GetMapping("/veterinario/{veterinarioId}")
        public CollectionModel<EntityModel<Cita>> listarCitasPorVeterinario(
                        @Parameter(description = "ID del veterinario") @PathVariable Long veterinarioId) {
                List<EntityModel<Cita>> citas = citaService.listarCitasPorVeterinario(veterinarioId).stream()
                                .map(cita -> {
                                        EntityModel<Cita> recurso = EntityModel.of(cita);
                                        recurso.add(linkTo(
                                                        methodOn(CitaController.class).obtenerCitaPorId(cita.getId()))
                                                        .withSelfRel());
                                        return recurso;
                                })
                                .collect(Collectors.toList());

                return CollectionModel.of(citas,
                                linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinarioId))
                                                .withSelfRel());
        }

        @Operation(summary = "Listar citas entre fechas", description = "Retorna las citas programadas en un rango de fechas")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
        })
        @GetMapping("/entre-fechas")
        public CollectionModel<EntityModel<Cita>> listarCitasEntreFechas(
                        @Parameter(description = "Fecha de inicio (ISO 8601)") @RequestParam String inicio,
                        @Parameter(description = "Fecha de fin (ISO 8601)") @RequestParam String fin) {
                LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
                LocalDateTime finParsed = LocalDateTime.parse(fin);
                List<EntityModel<Cita>> citas = citaService.listarCitasEntreFechas(inicioParsed, finParsed).stream()
                                .map(cita -> {
                                        EntityModel<Cita> recurso = EntityModel.of(cita);
                                        recurso.add(linkTo(
                                                        methodOn(CitaController.class).obtenerCitaPorId(cita.getId()))
                                                        .withSelfRel());
                                        return recurso;
                                })
                                .collect(Collectors.toList());

                return CollectionModel.of(citas,
                                linkTo(methodOn(CitaController.class).listarCitasEntreFechas(inicio, fin))
                                                .withSelfRel());
        }
}