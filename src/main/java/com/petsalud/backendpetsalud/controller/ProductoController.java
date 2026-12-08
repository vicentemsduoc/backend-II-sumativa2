package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;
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
@RequestMapping("/api/productos")
public class ProductoController {

        @Autowired
        private ProductoService productoService;

        @Operation(summary = "Agregar un nuevo producto", description = "Crea un producto en el inventario de la clínica")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Producto agregado correctamente"),
                        @ApiResponse(responseCode = "400", description = "Datos inválidos")
        })
        @PostMapping
        public ResponseEntity<EntityModel<Producto>> agregarProducto(@RequestBody Producto producto) {
                Producto nuevoProducto = productoService.agregarProducto(producto);
                EntityModel<Producto> recurso = EntityModel.of(nuevoProducto);
                recurso.add(linkTo(methodOn(ProductoController.class).obtenerProductoPorId(nuevoProducto.getId()))
                                .withSelfRel());
                recurso.add(linkTo(methodOn(ProductoController.class).listarProductos()).withRel("lista-productos"));
                return ResponseEntity.ok(recurso);
        }

        @Operation(summary = "Obtener un producto por ID", description = "Retorna los detalles de un producto específico")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
        })
        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
                        @Parameter(description = "ID del producto") @PathVariable Long id) {
                return productoService.obtenerProductoPorId(id)
                                .map(producto -> {
                                        EntityModel<Producto> recurso = EntityModel.of(producto);
                                        recurso.add(linkTo(methodOn(ProductoController.class).obtenerProductoPorId(id))
                                                        .withSelfRel());
                                        recurso.add(linkTo(methodOn(ProductoController.class).listarProductos())
                                                        .withRel("lista-productos"));
                                        return ResponseEntity.ok(recurso);
                                })
                                .orElse(ResponseEntity.notFound().build());
        }

        @Operation(summary = "Actualizar un producto", description = "Actualiza los datos de un producto existente")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
        })
        @PutMapping("/{id}")
        public ResponseEntity<EntityModel<Producto>> actualizarProducto(
                        @Parameter(description = "ID del producto") @PathVariable Long id,
                        @RequestBody Producto producto) {
                Producto productoActualizado = productoService.actualizarProducto(id, producto);
                EntityModel<Producto> recurso = EntityModel.of(productoActualizado);
                recurso.add(linkTo(methodOn(ProductoController.class).obtenerProductoPorId(id)).withSelfRel());
                recurso.add(linkTo(methodOn(ProductoController.class).listarProductos()).withRel("lista-productos"));
                return ResponseEntity.ok(recurso);
        }

        @Operation(summary = "Eliminar un producto", description = "Elimina un producto del inventario")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "204", description = "Producto eliminado correctamente"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarProducto(
                        @Parameter(description = "ID del producto a eliminar") @PathVariable Long id) {
                productoService.eliminarProducto(id);
                return ResponseEntity.noContent().build();
        }

        @Operation(summary = "Listar todos los productos", description = "Retorna el listado completo de productos")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
        })
        @GetMapping
        public CollectionModel<EntityModel<Producto>> listarProductos() {
                List<EntityModel<Producto>> productos = productoService.listarProductos().stream()
                                .map(producto -> {
                                        EntityModel<Producto> recurso = EntityModel.of(producto);
                                        recurso.add(linkTo(methodOn(ProductoController.class)
                                                        .obtenerProductoPorId(producto.getId())).withSelfRel());
                                        return recurso;
                                })
                                .collect(Collectors.toList());

                return CollectionModel.of(productos,
                                linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel());
        }

        @Operation(summary = "Listar productos por categoría", description = "Retorna los productos filtrados por categoría")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
        })
        @GetMapping("/categoria")
        public ResponseEntity<List<Producto>> listarProductosPorCategoria(
                        @Parameter(description = "Categoría del producto") @RequestParam String categoria) {
                List<Producto> productos = productoService.listarProductosPorCategoria(categoria);
                return ResponseEntity.ok(productos);
        }

        @Operation(summary = "Listar productos con stock bajo", description = "Retorna los productos cuyo stock es menor o igual a la cantidad indicada")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
        })
        @GetMapping("/stock-bajo")
        public ResponseEntity<List<Producto>> listarProductosConStockBajo(
                        @Parameter(description = "Cantidad máxima de stock") @RequestParam Integer cantidad) {
                List<Producto> productos = productoService.listarProductosConStockBajo(cantidad);
                return ResponseEntity.ok(productos);
        }
}