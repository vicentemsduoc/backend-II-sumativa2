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

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/recompensas")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(
            @PathVariable Long usuarioId,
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

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(@PathVariable Long id) {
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

    @GetMapping("/usuario/{usuarioId}")
    public CollectionModel<EntityModel<Recompensa>> listarRecompensasPorUsuario(@PathVariable Long usuarioId) {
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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRecompensa(@PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }
}