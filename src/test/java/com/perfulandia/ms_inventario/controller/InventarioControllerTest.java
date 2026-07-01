package com.perfulandia.ms_inventario.controller;

import java.util.Arrays;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfulandia.ms_inventario.model.EstadoStock;
import com.perfulandia.ms_inventario.model.ItemInventario;
import com.perfulandia.ms_inventario.service.InventarioService;

@WebMvcTest(InventarioController.class)
@ActiveProfiles("test")
public class InventarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventarioService inventarioService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testListarTodos_exitoso() throws Exception {
        // Given
        ItemInventario i1 = new ItemInventario(1L, 1L, 1L, 10, EstadoStock.DISPONIBLE);
        ItemInventario i2 = new ItemInventario(2L, 2L, 1L, 3, EstadoStock.BAJO_STOCK);
        Mockito.when(inventarioService.listarTodos()).thenReturn(Arrays.asList(i1, i2));

        // When - Then
        mockMvc.perform(get("/api/v1/inventario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idProducto", is(1)))
                .andExpect(jsonPath("$[1].idProducto", is(2)));
    }

    @Test
    void testObtenerPorIdProducto_exitoso() throws Exception {
        // Given
        ItemInventario item = new ItemInventario(1L, 1L, 1L, 10, EstadoStock.DISPONIBLE);
        Mockito.when(inventarioService.obtenerPorIdProducto(1L)).thenReturn(item);

        // When - Then
        mockMvc.perform(get("/api/v1/inventario/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProducto").value(1))
                .andExpect(jsonPath("$.cantidadDisponible").value(10))
                .andExpect(jsonPath("$.estadoStock").value("DISPONIBLE"));
    }

    @Test
    void testObtenerPorIdProducto_error() throws Exception {
        // Given
        Mockito.when(inventarioService.obtenerPorIdProducto(99L))
                .thenThrow(new RuntimeException("No existe inventario para el producto"));

        // When - Then
        mockMvc.perform(get("/api/v1/inventario/99"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testListarPorSucursal_exitoso() throws Exception {
        // Given
        ItemInventario i1 = new ItemInventario(1L, 1L, 2L, 10, EstadoStock.DISPONIBLE);
        ItemInventario i2 = new ItemInventario(2L, 2L, 2L, 0, EstadoStock.AGOTADO);
        Mockito.when(inventarioService.listarPorSucursal(2L)).thenReturn(Arrays.asList(i1, i2));

        // When - Then
        mockMvc.perform(get("/api/v1/inventario/sucursal/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idSucursal").value(2))
                .andExpect(jsonPath("$[1].estadoStock").value("AGOTADO"));
    }

    @Test
    void testAgregarItem_exitoso() throws Exception {
        // Given
        ItemInventario nuevo = new ItemInventario(null, 1L, 1L, 10, null);
        ItemInventario creado = new ItemInventario(1L, 1L, 1L, 10, EstadoStock.DISPONIBLE);
        Mockito.when(inventarioService.agregarItem(Mockito.any(ItemInventario.class))).thenReturn(creado);

        // When - Then
        mockMvc.perform(post("/api/v1/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadDisponible").value(10))
                .andExpect(jsonPath("$.estadoStock").value("DISPONIBLE"));
    }

    @Test
    void testAgregarItem_error() throws Exception {
        // Given
        ItemInventario duplicado = new ItemInventario(null, 1L, 1L, 10, null);
        Mockito.when(inventarioService.agregarItem(Mockito.any(ItemInventario.class)))
                .thenThrow(new RuntimeException("Ya existe inventario para este producto"));

        // When - Then
        mockMvc.perform(post("/api/v1/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicado)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testActualizarItem_exitoso() throws Exception {
        // Given
        ItemInventario datos = new ItemInventario(null, null, 2L, 3, null);
        ItemInventario actualizado = new ItemInventario(1L, 1L, 2L, 3, EstadoStock.BAJO_STOCK);
        Mockito.when(inventarioService.actualizarItem(Mockito.eq(1L), Mockito.any(ItemInventario.class)))
                .thenReturn(actualizado);

        // When - Then
        mockMvc.perform(put("/api/v1/inventario/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadDisponible").value(3))
                .andExpect(jsonPath("$.estadoStock").value("BAJO_STOCK"));
    }

    @Test
    void testActualizarItem_error() throws Exception {
        // Given
        ItemInventario datos = new ItemInventario(null, null, 1L, 5, null);
        Mockito.when(inventarioService.actualizarItem(Mockito.eq(99L), Mockito.any(ItemInventario.class)))
                .thenThrow(new RuntimeException("No existe inventario para el producto"));

        // When - Then
        mockMvc.perform(put("/api/v1/inventario/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testEliminarItem_exitoso() throws Exception {
        // Given
        Mockito.doNothing().when(inventarioService).eliminarItem(1L);

        // When - Then
        mockMvc.perform(delete("/api/v1/inventario/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testEliminarItem_error() throws Exception {
        // Given
        Mockito.doThrow(new RuntimeException("No existe inventario para el producto"))
                .when(inventarioService).eliminarItem(99L);

        // When - Then
        mockMvc.perform(delete("/api/v1/inventario/99"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testAjustarCantidad_exitoso() throws Exception {
        // Given
        ItemInventario ajustado = new ItemInventario(1L, 1L, 1L, 10, EstadoStock.DISPONIBLE);
        Mockito.when(inventarioService.ajustarCantidad(1L, 10)).thenReturn(ajustado);

        // When - Then
        mockMvc.perform(patch("/api/v1/inventario/1/cantidad")
                        .param("cantidad", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadDisponible").value(10))
                .andExpect(jsonPath("$.estadoStock").value("DISPONIBLE"));
    }

    @Test
    void testAjustarCantidad_error() throws Exception {
        // Given
        Mockito.when(inventarioService.ajustarCantidad(1L, -5))
                .thenThrow(new RuntimeException("La cantidad disponible no puede ser negativa"));

        // When - Then
        mockMvc.perform(patch("/api/v1/inventario/1/cantidad")
                        .param("cantidad", "-5"))
                .andExpect(status().isBadRequest());
    }
}