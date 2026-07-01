package com.perfulandia.ms_inventario.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.perfulandia.ms_inventario.model.EstadoStock;
import com.perfulandia.ms_inventario.model.ItemInventario;
import com.perfulandia.ms_inventario.repository.ItemInventarioRepository;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock
    private ItemInventarioRepository itemInventarioRepository;

    @InjectMocks
    private InventarioService inventarioService;

    @Test
    void testListarTodos_retornaLista() {
        // Given
        ItemInventario i1 = new ItemInventario(1L, 1L, 1L, 10, EstadoStock.DISPONIBLE);
        ItemInventario i2 = new ItemInventario(2L, 2L, 1L, 3, EstadoStock.BAJO_STOCK);
        when(itemInventarioRepository.findAll()).thenReturn(Arrays.asList(i1, i2));

        // When
        List<ItemInventario> resultado = inventarioService.listarTodos();

        // Then
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(itemInventarioRepository, times(1)).findAll();
    }

    @Test
    void testListarTodos_vacio() {
        // Given
        when(itemInventarioRepository.findAll()).thenReturn(List.of());

        // When
        List<ItemInventario> resultado = inventarioService.listarTodos();

        // Then
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(itemInventarioRepository, times(1)).findAll();
    }

    @Test
    void testObtenerPorIdProducto_existente() {
        // Given
        ItemInventario item = new ItemInventario(1L, 1L, 1L, 10, EstadoStock.DISPONIBLE);
        when(itemInventarioRepository.findByIdProducto(1L)).thenReturn(Optional.of(item));

        // When
        ItemInventario resultado = inventarioService.obtenerPorIdProducto(1L);

        // Then
        assertNotNull(resultado);
        assertEquals(1L, resultado.getIdProducto());
        assertEquals(EstadoStock.DISPONIBLE, resultado.getEstadoStock());
        verify(itemInventarioRepository, times(1)).findByIdProducto(1L);
    }

    @Test
    void testObtenerPorIdProducto_noExistente() {
        // Given
        when(itemInventarioRepository.findByIdProducto(99L)).thenReturn(Optional.empty());

        // When
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> inventarioService.obtenerPorIdProducto(99L));

        // Then
        assertEquals("No existe inventario para el producto", exception.getMessage());
    }

    @Test
    void testListarPorSucursal() {
        // Given
        ItemInventario i1 = new ItemInventario(1L, 1L, 2L, 10, EstadoStock.DISPONIBLE);
        ItemInventario i2 = new ItemInventario(2L, 2L, 2L, 4, EstadoStock.BAJO_STOCK);
        when(itemInventarioRepository.findByIdSucursal(2L)).thenReturn(Arrays.asList(i1, i2));

        // When
        List<ItemInventario> resultado = inventarioService.listarPorSucursal(2L);

        // Then
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(itemInventarioRepository, times(1)).findByIdSucursal(2L);
    }

    @Test
    void testAgregarItem_exitosoDisponible() {
        // Given
        ItemInventario item = new ItemInventario(null, 1L, 1L, 10, null);
        ItemInventario guardado = new ItemInventario(1L, 1L, 1L, 10, EstadoStock.DISPONIBLE);
        when(itemInventarioRepository.existsByIdProducto(1L)).thenReturn(false);
        when(itemInventarioRepository.save(any(ItemInventario.class))).thenReturn(guardado);

        // When
        ItemInventario resultado = inventarioService.agregarItem(item);

        // Then
        assertEquals(EstadoStock.DISPONIBLE, resultado.getEstadoStock());
        verify(itemInventarioRepository, times(1)).save(any(ItemInventario.class));
    }

    @Test
    void testAgregarItem_estadoAgotado() {
        // Given
        ItemInventario item = new ItemInventario(null, 2L, 1L, 0, null);
        ItemInventario guardado = new ItemInventario(2L, 2L, 1L, 0, EstadoStock.AGOTADO);
        when(itemInventarioRepository.existsByIdProducto(2L)).thenReturn(false);
        when(itemInventarioRepository.save(any(ItemInventario.class))).thenReturn(guardado);

        // When
        ItemInventario resultado = inventarioService.agregarItem(item);

        // Then
        assertEquals(EstadoStock.AGOTADO, resultado.getEstadoStock());
    }

    @Test
    void testAgregarItem_estadoBajoStock() {
        // Given
        ItemInventario item = new ItemInventario(null, 3L, 1L, 3, null);
        ItemInventario guardado = new ItemInventario(3L, 3L, 1L, 3, EstadoStock.BAJO_STOCK);
        when(itemInventarioRepository.existsByIdProducto(3L)).thenReturn(false);
        when(itemInventarioRepository.save(any(ItemInventario.class))).thenReturn(guardado);

        // When
        ItemInventario resultado = inventarioService.agregarItem(item);

        // Then
        assertEquals(EstadoStock.BAJO_STOCK, resultado.getEstadoStock());
    }

    @Test
    void testAgregarItem_cantidadNegativa_lanzaError() {
        // Given
        ItemInventario item = new ItemInventario(null, 1L, 1L, -5, null);

        // When
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> inventarioService.agregarItem(item));

        // Then
        assertEquals("La cantidad disponible no puede ser negativa", exception.getMessage());
        verify(itemInventarioRepository, never()).save(any(ItemInventario.class));
    }

    @Test
    void testAgregarItem_duplicado_lanzaError() {
        // Given
        ItemInventario item = new ItemInventario(null, 1L, 1L, 10, null);
        when(itemInventarioRepository.existsByIdProducto(1L)).thenReturn(true);

        // When
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> inventarioService.agregarItem(item));

        // Then
        assertEquals("Ya existe inventario para este producto", exception.getMessage());
        verify(itemInventarioRepository, never()).save(any(ItemInventario.class));
    }

    @Test
    void testActualizarItem_exitoso() {
        // Given
        ItemInventario existente = new ItemInventario(1L, 1L, 1L, 10, EstadoStock.DISPONIBLE);
        ItemInventario datosNuevos = new ItemInventario(null, null, 2L, 3, null);
        ItemInventario actualizado = new ItemInventario(1L, 1L, 2L, 3, EstadoStock.BAJO_STOCK);
        when(itemInventarioRepository.findByIdProducto(1L)).thenReturn(Optional.of(existente));
        when(itemInventarioRepository.save(existente)).thenReturn(actualizado);

        // When
        ItemInventario resultado = inventarioService.actualizarItem(1L, datosNuevos);

        // Then
        assertEquals(EstadoStock.BAJO_STOCK, resultado.getEstadoStock());
        assertEquals(3, resultado.getCantidadDisponible());
        verify(itemInventarioRepository, times(1)).save(existente);
    }

    @Test
    void testActualizarItem_noExistente_lanzaError() {
        // Given
        ItemInventario datosNuevos = new ItemInventario(null, null, 1L, 5, null);
        when(itemInventarioRepository.findByIdProducto(99L)).thenReturn(Optional.empty());

        // When
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> inventarioService.actualizarItem(99L, datosNuevos));

        // Then
        assertEquals("No existe inventario para el producto", exception.getMessage());
        verify(itemInventarioRepository, never()).save(any(ItemInventario.class));
    }

    @Test
    void testEliminarItem_exitoso() {
        // Given
        ItemInventario existente = new ItemInventario(1L, 1L, 1L, 10, EstadoStock.DISPONIBLE);
        when(itemInventarioRepository.findByIdProducto(1L)).thenReturn(Optional.of(existente));

        // When
        inventarioService.eliminarItem(1L);

        // Then
        verify(itemInventarioRepository, times(1)).delete(existente);
    }

    @Test
    void testEliminarItem_noExistente_lanzaError() {
        // Given
        when(itemInventarioRepository.findByIdProducto(99L)).thenReturn(Optional.empty());

        // When
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> inventarioService.eliminarItem(99L));

        // Then
        assertEquals("No existe inventario para el producto", exception.getMessage());
        verify(itemInventarioRepository, never()).delete(any(ItemInventario.class));
    }

    @Test
    void testAjustarCantidad_exitosoDisponible() {
        // Given
        ItemInventario existente = new ItemInventario(1L, 1L, 1L, 3, EstadoStock.BAJO_STOCK);
        ItemInventario ajustado = new ItemInventario(1L, 1L, 1L, 20, EstadoStock.DISPONIBLE);
        when(itemInventarioRepository.findByIdProducto(1L)).thenReturn(Optional.of(existente));
        when(itemInventarioRepository.save(existente)).thenReturn(ajustado);

        // When
        ItemInventario resultado = inventarioService.ajustarCantidad(1L, 20);

        // Then
        assertEquals(20, resultado.getCantidadDisponible());
        assertEquals(EstadoStock.DISPONIBLE, resultado.getEstadoStock());
    }

    @Test
    void testAjustarCantidad_ceroAgotado() {
        // Given
        ItemInventario existente = new ItemInventario(1L, 1L, 1L, 5, EstadoStock.BAJO_STOCK);
        ItemInventario ajustado = new ItemInventario(1L, 1L, 1L, 0, EstadoStock.AGOTADO);
        when(itemInventarioRepository.findByIdProducto(1L)).thenReturn(Optional.of(existente));
        when(itemInventarioRepository.save(existente)).thenReturn(ajustado);

        // When
        ItemInventario resultado = inventarioService.ajustarCantidad(1L, 0);

        // Then
        assertEquals(EstadoStock.AGOTADO, resultado.getEstadoStock());
    }

    @Test
    void testAjustarCantidad_bajoStock() {
        // Given
        ItemInventario existente = new ItemInventario(1L, 1L, 1L, 10, EstadoStock.DISPONIBLE);
        ItemInventario ajustado = new ItemInventario(1L, 1L, 1L, 3, EstadoStock.BAJO_STOCK);
        when(itemInventarioRepository.findByIdProducto(1L)).thenReturn(Optional.of(existente));
        when(itemInventarioRepository.save(existente)).thenReturn(ajustado);

        // When
        ItemInventario resultado = inventarioService.ajustarCantidad(1L, 3);

        // Then
        assertEquals(EstadoStock.BAJO_STOCK, resultado.getEstadoStock());
    }

    @Test
    void testAjustarCantidad_negativa_lanzaError() {
        // Given
        ItemInventario existente = new ItemInventario(1L, 1L, 1L, 10, EstadoStock.DISPONIBLE);
        when(itemInventarioRepository.findByIdProducto(1L)).thenReturn(Optional.of(existente));

        // When
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> inventarioService.ajustarCantidad(1L, -3));

        // Then
        assertEquals("La cantidad disponible no puede ser negativa", exception.getMessage());
        verify(itemInventarioRepository, never()).save(any(ItemInventario.class));
    }

    @Test
    void testAjustarCantidad_noExistente_lanzaError() {
        // Given
        when(itemInventarioRepository.findByIdProducto(99L)).thenReturn(Optional.empty());

        // When
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> inventarioService.ajustarCantidad(99L, 10));

        // Then
        assertEquals("No existe inventario para el producto", exception.getMessage());
        verify(itemInventarioRepository, never()).save(any(ItemInventario.class));
    }
}