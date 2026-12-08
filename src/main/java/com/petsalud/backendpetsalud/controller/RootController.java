package com.petsalud.backendpetsalud.controller;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api")
public class RootController {

    @GetMapping
    public RepresentationModel<?> getRoot() {
        RepresentationModel<?> root = new RepresentationModel<>();

        root.add(linkTo(methodOn(RootController.class).getRoot()).withSelfRel());
        root.add(linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("usuarios"));
        root.add(linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"));
        root.add(linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"));

        return root;
    }
}