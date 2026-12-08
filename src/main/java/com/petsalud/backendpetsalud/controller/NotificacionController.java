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

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Notificacion>> enviarNotificacion(
            @PathVariable Long usuarioId,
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

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Notificacion>> obtenerNotificacionPorId(@PathVariable Long id) {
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

    @GetMapping("/usuario/{usuarioId}")
    public CollectionModel<EntityModel<Notificacion>> listarNotificacionesPorUsuario(@PathVariable Long usuarioId) {
        List<EntityModel<Notificacion>> notificaciones = notificacionService.listarNotificacionesPorUsuario(usuarioId)
                .stream()
                .map(notificacion -> {
                    EntityModel<Notificacion> recurso = EntityModel.of(notificacion);
                    recurso.add(linkTo(methodOn(NotificacionController.class)
                            .obtenerNotificacionPorId(notificacion.getId())).withSelfRel());
                    return recurso;
                })
                .collect(Collectors.toList());

        return CollectionModel.of(notificaciones,
                linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(usuarioId)).withSelfRel());
    }

    @GetMapping("/usuario/{usuarioId}/no-leidas")
    public CollectionModel<EntityModel<Notificacion>> listarNotificacionesNoLeidas(@PathVariable Long usuarioId) {
        List<EntityModel<Notificacion>> notificaciones = notificacionService.listarNotificacionesNoLeidas(usuarioId)
                .stream()
                .map(notificacion -> {
                    EntityModel<Notificacion> recurso = EntityModel.of(notificacion);
                    recurso.add(linkTo(methodOn(NotificacionController.class)
                            .obtenerNotificacionPorId(notificacion.getId())).withSelfRel());
                    return recurso;
                })
                .collect(Collectors.toList());

        return CollectionModel.of(notificaciones,
                linkTo(methodOn(NotificacionController.class).listarNotificacionesNoLeidas(usuarioId)).withSelfRel());
    }

    @PutMapping("/{id}/leida")
    public ResponseEntity<Void> marcarComoLeida(@PathVariable Long id) {
        notificacionService.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarNotificacion(@PathVariable Long id) {
        notificacionService.eliminarNotificacion(id);
        return ResponseEntity.noContent().build();
    }
}