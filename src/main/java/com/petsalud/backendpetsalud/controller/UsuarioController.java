package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping("/registro")
    public ResponseEntity<EntityModel<Usuario>> registrarUsuario(@RequestBody Usuario usuario) {
        Usuario nuevoUsuario = usuarioService.registrarUsuario(usuario);
        EntityModel<Usuario> recurso = EntityModel.of(nuevoUsuario);
        recurso.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(nuevoUsuario.getId())).withSelfRel());
        recurso.add(linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("lista-usuarios"));
        return ResponseEntity.ok(recurso);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> obtenerUsuarioPorId(@PathVariable Long id) {
        return usuarioService.obtenerUsuarioPorId(id)
                .map(usuario -> {
                    EntityModel<Usuario> recurso = EntityModel.of(usuario);
                    recurso.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(id)).withSelfRel());
                    recurso.add(linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("lista-usuarios"));

                    recurso.add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(id))
                            .withRel("mascotas"));
                    recurso.add(linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(id))
                            .withRel("citas-como-veterinario"));
                    recurso.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(id))
                            .withRel("notificaciones"));
                    recurso.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(id))
                            .withRel("recompensas"));
                    recurso.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(id))
                            .withRel("ventas"));

                    return ResponseEntity.ok(recurso);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> actualizarUsuario(@PathVariable Long id, @RequestBody Usuario usuario) {
        Usuario usuarioActualizado = usuarioService.actualizarUsuario(id, usuario);
        EntityModel<Usuario> recurso = EntityModel.of(usuarioActualizado);
        recurso.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(id)).withSelfRel());
        return ResponseEntity.ok(recurso);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public CollectionModel<EntityModel<Usuario>> listarUsuarios() {
        List<EntityModel<Usuario>> usuarios = usuarioService.listarUsuarios().stream()
                .map(usuario -> {
                    EntityModel<Usuario> recurso = EntityModel.of(usuario);
                    recurso.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuario.getId()))
                            .withSelfRel());
                    return recurso;
                })
                .collect(Collectors.toList());

        return CollectionModel.of(usuarios, linkTo(methodOn(UsuarioController.class).listarUsuarios()).withSelfRel());
    }
}