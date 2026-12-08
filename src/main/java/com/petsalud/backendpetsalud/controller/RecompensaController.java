package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.service.RecompensaService;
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
@RequestMapping("/api/recompensas")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @Operation(summary = "Agregar una nueva recompensa", description = "Crea una recompensa asociada a un usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Recompensa agregada correctamente"),
            @ApiResponse(responseCode = "400", description = "Usuario no encontrado")
    })
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(
            @Parameter(description = "ID del usuario") @PathVariable Long usuarioId,
            @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        EntityModel<Recompensa> recurso = EntityModel.of(nuevaRecompensa);
        recurso.add(linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(nuevaRecompensa.getId()))
                .withSelfRel());
        recurso.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId))
                .withRel("recompensas-del-usuario"));
        recurso.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
        return ResponseEntity.ok(recurso);
    }

    @Operation(summary = "Obtener una recompensa por ID", description = "Retorna los detalles de una recompensa específica")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Recompensa encontrada"),
            @ApiResponse(responseCode = "404", description = "Recompensa no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(
            @Parameter(description = "ID de la recompensa") @PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(recompensa -> {
                    EntityModel<Recompensa> recurso = EntityModel.of(recompensa);
                    recurso.add(linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(id)).withSelfRel());

                    if (recompensa.getUsuario() != null) {
                        recurso.add(linkTo(methodOn(UsuarioController.class)
                                .obtenerUsuarioPorId(recompensa.getUsuario().getId())).withRel("usuario"));
                        recurso.add(linkTo(methodOn(RecompensaController.class)
                                .listarRecompensasPorUsuario(recompensa.getUsuario().getId()))
                                .withRel("recompensas-del-usuario"));
                    }

                    return ResponseEntity.ok(recurso);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar recompensas por usuario", description = "Retorna todas las recompensas de un usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    })
    @GetMapping("/usuario/{usuarioId}")
    public CollectionModel<EntityModel<Recompensa>> listarRecompensasPorUsuario(
            @Parameter(description = "ID del usuario") @PathVariable Long usuarioId) {
        List<EntityModel<Recompensa>> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId).stream()
                .map(recompensa -> {
                    EntityModel<Recompensa> recurso = EntityModel.of(recompensa);
                    recurso.add(linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(recompensa.getId()))
                            .withSelfRel());
                    return recurso;
                })
                .collect(Collectors.toList());

        return CollectionModel.of(recompensas,
                linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withSelfRel());
    }

    @Operation(summary = "Eliminar una recompensa", description = "Elimina una recompensa del sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Recompensa eliminada correctamente"),
            @ApiResponse(responseCode = "404", description = "Recompensa no encontrada", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRecompensa(
            @Parameter(description = "ID de la recompensa a eliminar") @PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }
}