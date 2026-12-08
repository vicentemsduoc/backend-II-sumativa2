package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.service.NotificacionService;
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
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @Operation(summary = "Crear una nueva notificación", description = "Genera una notificación asociada a un usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notificación creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Usuario no encontrado")
    })
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Notificacion>> enviarNotificacion(
            @Parameter(description = "ID del usuario destinatario") @PathVariable Long usuarioId,
            @RequestBody Notificacion notificacion) {
        Notificacion nuevaNotificacion = notificacionService.enviarNotificacion(usuarioId, notificacion);
        EntityModel<Notificacion> recurso = EntityModel.of(nuevaNotificacion);
        recurso.add(linkTo(methodOn(NotificacionController.class).obtenerNotificacionPorId(nuevaNotificacion.getId()))
                .withSelfRel());
        recurso.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId))
                .withRel("notificaciones-del-usuario"));
        recurso.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
        return ResponseEntity.ok(recurso);
    }

    @Operation(summary = "Obtener una notificación por ID", description = "Retorna los detalles de una notificación específica")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notificación encontrada"),
            @ApiResponse(responseCode = "404", description = "Notificación no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Notificacion>> obtenerNotificacionPorId(
            @Parameter(description = "ID de la notificación") @PathVariable Long id) {
        return notificacionService.obtenerNotificacionPorId(id)
                .map(notificacion -> {
                    EntityModel<Notificacion> recurso = EntityModel.of(notificacion);
                    recurso.add(
                            linkTo(methodOn(NotificacionController.class).obtenerNotificacionPorId(id)).withSelfRel());

                    if (notificacion.getUsuario() != null) {
                        recurso.add(linkTo(methodOn(UsuarioController.class)
                                .obtenerUsuarioPorId(notificacion.getUsuario().getId())).withRel("usuario"));
                        recurso.add(linkTo(methodOn(NotificacionController.class)
                                .listarNotificacionesPorUsuario(notificacion.getUsuario().getId()))
                                .withRel("notificaciones-del-usuario"));
                    }

                    return ResponseEntity.ok(recurso);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar notificaciones por usuario", description = "Retorna todas las notificaciones de un usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    })
    @GetMapping("/usuario/{usuarioId}")
    public CollectionModel<EntityModel<Notificacion>> listarNotificacionesPorUsuario(
            @Parameter(description = "ID del usuario") @PathVariable Long usuarioId) {
        List<EntityModel<Notificacion>> notificaciones = notificacionService.listarNotificacionesPorUsuario(usuarioId)
                .stream()
                .map(notificacion -> {
                    EntityModel<Notificacion> recurso = EntityModel.of(notificacion);
                    recurso.add(linkTo(
                            methodOn(NotificacionController.class).obtenerNotificacionPorId(notificacion.getId()))
                            .withSelfRel());
                    return recurso;
                })
                .collect(Collectors.toList());

        return CollectionModel.of(notificaciones,
                linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId)).withSelfRel());
    }

    @Operation(summary = "Eliminar una notificación", description = "Elimina una notificación del sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Notificación eliminada correctamente"),
            @ApiResponse(responseCode = "404", description = "Notificación no encontrada", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarNotificacion(
            @Parameter(description = "ID de la notificación a eliminar") @PathVariable Long id) {
        notificacionService.eliminarNotificacion(id);
        return ResponseEntity.noContent().build();
    }
}