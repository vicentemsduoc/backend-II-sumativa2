package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/expedientes")
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @PostMapping
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @RequestParam Long mascotaId,
            @RequestParam Long veterinarioId,
            @RequestBody ExpedienteMedico registro) {
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, registro);
        EntityModel<ExpedienteMedico> recurso = EntityModel.of(nuevoRegistro);
        recurso.add(linkTo(methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(nuevoRegistro.getId()))
                .withSelfRel());
        recurso.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId))
                .withRel("registros-de-la-mascota"));
        return ResponseEntity.ok(recurso);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(@PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(registro -> {
                    EntityModel<ExpedienteMedico> recurso = EntityModel.of(registro);
                    recurso.add(
                            linkTo(methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(id)).withSelfRel());

                    if (registro.getMascota() != null) {
                        recurso.add(linkTo(methodOn(MascotaController.class)
                                .obtenerMascotaPorId(registro.getMascota().getId())).withRel("mascota"));
                        recurso.add(linkTo(methodOn(ExpedienteMedicoController.class)
                                .listarRegistrosPorMascota(registro.getMascota().getId()))
                                .withRel("registros-de-la-mascota"));
                    }

                    if (registro.getVeterinario() != null) {
                        recurso.add(linkTo(methodOn(UsuarioController.class)
                                .obtenerUsuarioPorId(registro.getVeterinario().getId())).withRel("veterinario"));
                    }

                    return ResponseEntity.ok(recurso);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/mascota/{mascotaId}")
    public CollectionModel<EntityModel<ExpedienteMedico>> listarRegistrosPorMascota(@PathVariable Long mascotaId) {
        List<EntityModel<ExpedienteMedico>> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId)
                .stream()
                .map(registro -> {
                    EntityModel<ExpedienteMedico> recurso = EntityModel.of(registro);
                    recurso.add(
                            linkTo(methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(registro.getId()))
                                    .withSelfRel());
                    return recurso;
                })
                .collect(Collectors.toList());
        return CollectionModel.of(registros,
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withSelfRel());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRegistro(@PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }
}