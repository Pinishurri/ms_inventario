package com.perfulandia.ms_inventario.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.perfulandia.ms_inventario.model.EstadoStock;
import com.perfulandia.ms_inventario.model.ItemInventario;
import com.perfulandia.ms_inventario.repository.ItemInventarioRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class InventarioService {

    @Autowired
    private ItemInventarioRepository itemInventarioRepository;

    public List<ItemInventario> listarTodos() {
        return itemInventarioRepository.findAll();
    }

    public ItemInventario obtenerPorIdProducto(Long idProducto) {
        return itemInventarioRepository.findByIdProducto(idProducto)
                .orElseThrow(() -> new RuntimeException(
                        "No existe inventario para el producto"));
    }

    public List<ItemInventario> listarPorSucursal(Long idSucursal) {
        return itemInventarioRepository.findByIdSucursal(idSucursal);
    }

    public ItemInventario agregarItem(ItemInventario item) {
        if (item.getCantidadDisponible() < 0) {
            throw new RuntimeException(
                    "La cantidad disponible no puede ser negativa");
        }
        if (itemInventarioRepository.existsByIdProducto(item.getIdProducto())) {
            throw new RuntimeException(
                    "Ya existe inventario para este producto");
        }
        item.setEstadoStock(calcularEstadoStock(item.getCantidadDisponible()));
        return itemInventarioRepository.save(item);
    }

    public ItemInventario actualizarItem(Long idProducto, ItemInventario itemActualizado) {
        ItemInventario existente = itemInventarioRepository.findByIdProducto(idProducto)
                .orElseThrow(() -> new RuntimeException(
                        "No existe inventario para el producto"));

        if (itemActualizado.getCantidadDisponible() < 0) {
            throw new RuntimeException(
                    "La cantidad disponible no puede ser negativa");
        }

        existente.setIdSucursal(itemActualizado.getIdSucursal());
        existente.setCantidadDisponible(itemActualizado.getCantidadDisponible());
        existente.setEstadoStock(
                calcularEstadoStock(itemActualizado.getCantidadDisponible()));

        return itemInventarioRepository.save(existente);
    }

    public void eliminarItem(Long idProducto) {
        ItemInventario existente = itemInventarioRepository.findByIdProducto(idProducto)
                .orElseThrow(() -> new RuntimeException(
                        "No existe inventario para el producto"));
        itemInventarioRepository.delete(existente);
    }

    public ItemInventario ajustarCantidad(Long idProducto, int cantidad) {
        ItemInventario existente = itemInventarioRepository.findByIdProducto(idProducto)
                .orElseThrow(() -> new RuntimeException(
                        "No existe inventario para el producto"));

        if (cantidad < 0) {
            throw new RuntimeException(
                    "La cantidad disponible no puede ser negativa");
        }

        existente.setCantidadDisponible(cantidad);
        existente.setEstadoStock(calcularEstadoStock(cantidad));
        return itemInventarioRepository.save(existente);
    }

    private EstadoStock calcularEstadoStock(int cantidad) {
        if (cantidad == 0) {
            return EstadoStock.AGOTADO;
        } else if (cantidad <= 5) {
            return EstadoStock.BAJO_STOCK;
        } else {
            return EstadoStock.DISPONIBLE;
        }
    }
}