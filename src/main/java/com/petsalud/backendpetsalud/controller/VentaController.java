package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.service.VentaService;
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
@RequestMapping("/api/ventas")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Operation(summary = "Realizar una nueva venta", description = "Registra una venta asociada a un usuario y una lista de productos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Venta realizada correctamente"),
            @ApiResponse(responseCode = "400", description = "Usuario o productos no encontrados, o stock insuficiente")
    })
    @PostMapping
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @Parameter(description = "ID del usuario que realiza la compra") @RequestParam Long usuarioId,
            @RequestBody List<Long> productosIds) {
        Venta nuevaVenta = ventaService.realizarVenta(usuarioId, productosIds);
        EntityModel<Venta> recurso = EntityModel.of(nuevaVenta);
        recurso.add(linkTo(methodOn(VentaController.class).obtenerVentaPorId(nuevaVenta.getId())).withSelfRel());
        recurso.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId))
                .withRel("ventas-del-usuario"));
        recurso.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
        return ResponseEntity.ok(recurso);
    }

    @Operation(summary = "Obtener una venta por ID", description = "Retorna los detalles de una venta específica")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(
            @Parameter(description = "ID de la venta") @PathVariable Long id) {
        return ventaService.obtenerVentaPorId(id)
                .map(venta -> {
                    EntityModel<Venta> recurso = EntityModel.of(venta);
                    recurso.add(linkTo(methodOn(VentaController.class).obtenerVentaPorId(id)).withSelfRel());

                    if (venta.getUsuario() != null) {
                        recurso.add(linkTo(methodOn(UsuarioController.class)
                                .obtenerUsuarioPorId(venta.getUsuario().getId())).withRel("usuario"));
                        recurso.add(linkTo(methodOn(VentaController.class)
                                .listarVentasPorUsuario(venta.getUsuario().getId())).withRel("ventas-del-usuario"));
                    }

                    return ResponseEntity.ok(recurso);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar ventas por usuario", description = "Retorna todas las ventas realizadas por un usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    })
    @GetMapping("/usuario/{usuarioId}")
    public CollectionModel<EntityModel<Venta>> listarVentasPorUsuario(
            @Parameter(description = "ID del usuario") @PathVariable Long usuarioId) {
        List<EntityModel<Venta>> ventas = ventaService.listarVentasPorUsuario(usuarioId).stream()
                .map(venta -> {
                    EntityModel<Venta> recurso = EntityModel.of(venta);
                    recurso.add(linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel());
                    return recurso;
                })
                .collect(Collectors.toList());

        return CollectionModel.of(ventas,
                linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withSelfRel());
    }

    @Operation(summary = "Listar todas las ventas", description = "Retorna el historial completo de ventas")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    })
    @GetMapping
    public CollectionModel<EntityModel<Venta>> listarTodasLasVentas() {
        List<EntityModel<Venta>> ventas = ventaService.listarTodasLasVentas().stream()
                .map(venta -> {
                    EntityModel<Venta> recurso = EntityModel.of(venta);
                    recurso.add(linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel());
                    return recurso;
                })
                .collect(Collectors.toList());

        return CollectionModel.of(ventas, linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withSelfRel());
    }
}