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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Operation(summary = "Registrar un nuevo usuario", description = "Crea un usuario en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario registrado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o email ya existente")
    })
    @PostMapping("/registro")
    public ResponseEntity<EntityModel<Usuario>> registrarUsuario(@RequestBody Usuario usuario) {
        Usuario nuevoUsuario = usuarioService.registrarUsuario(usuario);
        EntityModel<Usuario> recurso = EntityModel.of(nuevoUsuario);
        recurso.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(nuevoUsuario.getId())).withSelfRel());
        recurso.add(linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("lista-usuarios"));
        return ResponseEntity.ok(recurso);
    }

    @Operation(summary = "Obtener un usuario por ID", description = "Retorna los detalles de un usuario específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> obtenerUsuarioPorId(
            @Parameter(description = "ID del usuario") @PathVariable Long id) {
        return usuarioService.obtenerUsuarioPorId(id)
                .map(usuario -> {
                    EntityModel<Usuario> recurso = EntityModel.of(usuario);
                    recurso.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(id)).withSelfRel());
                    recurso.add(linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("lista-usuarios"));
                    recurso.add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(id))
                            .withRel("mascotas"));
                    recurso.add(linkTo(methodOn(NotificacionController.class).listarNotificacionesPorUsuario(id))
                            .withRel("notificaciones"));
                    recurso.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(id))
                            .withRel("recompensas"));
                    recurso.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(id)).withRel("ventas"));
                    return ResponseEntity.ok(recurso);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar un usuario", description = "Actualiza los datos de un usuario existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> actualizarUsuario(
            @Parameter(description = "ID del usuario") @PathVariable Long id,
            @RequestBody Usuario usuario) {
        Usuario usuarioActualizado = usuarioService.actualizarUsuario(id, usuario);
        EntityModel<Usuario> recurso = EntityModel.of(usuarioActualizado);
        recurso.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(id)).withSelfRel());
        return ResponseEntity.ok(recurso);
    }

    @Operation(summary = "Eliminar un usuario", description = "Elimina un usuario del sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @Parameter(description = "ID del usuario a eliminar") @PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar todos los usuarios", description = "Retorna el listado completo de usuarios")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    })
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