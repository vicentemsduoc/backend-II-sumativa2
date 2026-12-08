package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/mascotas")
public class MascotaController {

        @Autowired
        private MascotaService mascotaService;

        @Operation(summary = "Registrar una nueva mascota", description = "Crea una mascota y la asocia a un propietario")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Mascota registrada correctamente"),
                        @ApiResponse(responseCode = "400", description = "Datos inválidos o propietario no encontrado")
        })
        @PostMapping("/propietario/{propietarioId}")
        public ResponseEntity<EntityModel<Mascota>> registrarMascota(
                        @Parameter(description = "ID del propietario") @PathVariable Long propietarioId,
                        @RequestBody Mascota mascota) {
                Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);

                EntityModel<Mascota> recurso = EntityModel.of(nuevaMascota);
                recurso.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(nuevaMascota.getId()))
                                .withSelfRel());
                recurso.add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId))
                                .withRel("mascotas-del-propietario"));
                recurso.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(propietarioId))
                                .withRel("propietario"));
                return ResponseEntity.ok(recurso);
        }

        @Operation(summary = "Obtener una mascota por ID", description = "Retorna los detalles de una mascota específica")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Mascota encontrada"),
                        @ApiResponse(responseCode = "404", description = "Mascota no encontrada", content = @Content)
        })
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(
                        @Parameter(description = "ID de la mascota") @PathVariable Long id) {
                return mascotaService.obtenerMascotaPorId(id)
                                .map(mascota -> {
                                        EntityModel<Mascota> recurso = EntityModel.of(mascota);
                                        recurso.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(id))
                                                        .withSelfRel());

                                        if (mascota.getPropietario() != null) {
                                                recurso.add(linkTo(methodOn(UsuarioController.class)
                                                                .obtenerUsuarioPorId(mascota.getPropietario().getId()))
                                                                .withRel("propietario"));
                                                recurso.add(linkTo(methodOn(MascotaController.class)
                                                                .listarMascotasPorPropietario(
                                                                                mascota.getPropietario().getId()))
                                                                .withRel("mascotas-del-propietario"));
                                        }

                                        return ResponseEntity.ok(recurso);
                                })
                                .orElse(ResponseEntity.notFound().build());
        }

        @Operation(summary = "Actualizar una mascota", description = "Actualiza los datos de una mascota existente")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Mascota actualizada correctamente"),
                        @ApiResponse(responseCode = "404", description = "Mascota no encontrada", content = @Content)
        })
        @PutMapping("/{id}")
        public ResponseEntity<EntityModel<Mascota>> actualizarMascota(
                        @Parameter(description = "ID de la mascota") @PathVariable Long id,
                        @RequestBody Mascota mascota) {
                Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
                EntityModel<Mascota> recurso = EntityModel.of(mascotaActualizada);
                recurso.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(id)).withSelfRel());
                return ResponseEntity.ok(recurso);
        }

        @Operation(summary = "Eliminar una mascota", description = "Elimina una mascota del sistema")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "204", description = "Mascota eliminada correctamente"),
                        @ApiResponse(responseCode = "404", description = "Mascota no encontrada", content = @Content)
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarMascota(
                        @Parameter(description = "ID de la mascota a eliminar") @PathVariable Long id) {
                mascotaService.eliminarMascota(id);
                return ResponseEntity.noContent().build();
        }

        @Operation(summary = "Listar mascotas por propietario", description = "Retorna todas las mascotas de un propietario")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
        })
        @GetMapping("/propietario/{propietarioId}")
        public CollectionModel<EntityModel<Mascota>> listarMascotasPorPropietario(
                        @Parameter(description = "ID del propietario") @PathVariable Long propietarioId) {
                List<EntityModel<Mascota>> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId)
                                .stream()
                                .map(mascota -> {
                                        EntityModel<Mascota> recurso = EntityModel.of(mascota);
                                        recurso.add(linkTo(methodOn(MascotaController.class)
                                                        .obtenerMascotaPorId(mascota.getId())).withSelfRel());
                                        return recurso;
                                })
                                .collect(Collectors.toList());

                return CollectionModel.of(mascotas,
                                linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId))
                                                .withSelfRel());
        }
}