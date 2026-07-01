package com.perfulandia.ms_inventario.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.perfulandia.ms_inventario.model.ItemInventario;
import com.perfulandia.ms_inventario.service.InventarioService;

@RestController
@RequestMapping("/api/v1/inventario")
public class InventarioController {

    @Autowired
    private InventarioService inventarioService;

    @GetMapping
    public ResponseEntity<List<ItemInventario>> listarTodos() {
        return ResponseEntity.ok(inventarioService.listarTodos());
    }

    @GetMapping("/{idProducto}")
    public ResponseEntity<ItemInventario> obtenerPorIdProducto(
            @PathVariable Long idProducto) {
        ItemInventario item = inventarioService.obtenerPorIdProducto(idProducto);
        return ResponseEntity.ok(item);
    }

    @GetMapping("/sucursal/{idSucursal}")
    public ResponseEntity<List<ItemInventario>> listarPorSucursal(
            @PathVariable Long idSucursal) {
        return ResponseEntity.ok(inventarioService.listarPorSucursal(idSucursal));
    }

    @PostMapping
    public ResponseEntity<ItemInventario> agregarItem(
            @RequestBody ItemInventario item) {
        ItemInventario creado = inventarioService.agregarItem(item);
        return ResponseEntity.ok(creado);
    }

    @PutMapping("/{idProducto}")
    public ResponseEntity<ItemInventario> actualizarItem(
            @PathVariable Long idProducto,
            @RequestBody ItemInventario item) {
        ItemInventario actualizado = inventarioService.actualizarItem(idProducto, item);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{idProducto}")
    public ResponseEntity<Void> eliminarItem(@PathVariable Long idProducto) {
        inventarioService.eliminarItem(idProducto);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{idProducto}/cantidad")
    public ResponseEntity<ItemInventario> ajustarCantidad(
            @PathVariable Long idProducto,
            @RequestParam int cantidad) {
        ItemInventario item = inventarioService.ajustarCantidad(idProducto, cantidad);
        return ResponseEntity.ok(item);
    }
}