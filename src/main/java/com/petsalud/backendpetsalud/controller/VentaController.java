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

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @PostMapping
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @RequestParam Long usuarioId,
            @RequestBody List<Long> productosIds) {
        Venta nuevaVenta = ventaService.realizarVenta(usuarioId, productosIds);
        EntityModel<Venta> recurso = EntityModel.of(nuevaVenta);
        recurso.add(linkTo(methodOn(VentaController.class).obtenerVentaPorId(nuevaVenta.getId())).withSelfRel());
        recurso.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId))
                .withRel("ventas-del-usuario"));
        return ResponseEntity.ok(recurso);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(@PathVariable Long id) {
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

    @GetMapping("/usuario/{usuarioId}")
    public CollectionModel<EntityModel<Venta>> listarVentasPorUsuario(@PathVariable Long usuarioId) {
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