package com.perfulandia.ms_inventario.controller;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfulandia.ms_inventario.model.EstadoStock;
import com.perfulandia.ms_inventario.model.ItemInventario;
import com.perfulandia.ms_inventario.repository.ItemInventarioRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InventarioControllerITTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ItemInventarioRepository itemInventarioRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void cleanDb() {
        itemInventarioRepository.deleteAll();
    }

    @Test
    void testAgregarYConsultarItem() throws Exception {
        // Given
        ItemInventario nuevo = new ItemInventario(null, 1L, 1L, 10, null);

        // When - Then (POST)
        mockMvc.perform(post("/api/v1/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadDisponible").value(10))
                .andExpect(jsonPath("$.estadoStock").value("DISPONIBLE"));

        // When - Then (GET)
        mockMvc.perform(get("/api/v1/inventario/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProducto").value(1))
                .andExpect(jsonPath("$.cantidadDisponible").value(10));

        assertEquals(1, itemInventarioRepository.findAll().size());
    }

    @Test
    void testAjustarCantidadYVerificarEstado() throws Exception {
        // Given
        ItemInventario item = new ItemInventario(null, 2L, 1L, 10, EstadoStock.DISPONIBLE);
        itemInventarioRepository.save(item);

        // When - Then (PATCH)
        mockMvc.perform(patch("/api/v1/inventario/2/cantidad")
                        .param("cantidad", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadDisponible").value(3))
                .andExpect(jsonPath("$.estadoStock").value("BAJO_STOCK"));

        Optional<ItemInventario> enH2 = itemInventarioRepository.findByIdProducto(2L);
        assertTrue(enH2.isPresent());
        assertEquals(3, enH2.get().getCantidadDisponible());
        assertEquals(EstadoStock.BAJO_STOCK, enH2.get().getEstadoStock());
    }

    @Test
    void testEliminarItem() throws Exception {
        // Given
        ItemInventario item = new ItemInventario(null, 3L, 1L, 8, EstadoStock.DISPONIBLE);
        itemInventarioRepository.save(item);

        // When - Then (DELETE)
        mockMvc.perform(delete("/api/v1/inventario/3"))
                .andExpect(status().isNoContent());

        // When - Then (GET → 400 porque RuntimeException es manejada como Bad Request)
        mockMvc.perform(get("/api/v1/inventario/3"))
                .andExpect(status().isBadRequest());

        assertTrue(itemInventarioRepository.findByIdProducto(3L).isEmpty());
    }

    @Test
    void testConsultarPorSucursal() throws Exception {
        // Given
        itemInventarioRepository.save(new ItemInventario(null, 4L, 5L, 10, EstadoStock.DISPONIBLE));
        itemInventarioRepository.save(new ItemInventario(null, 5L, 5L, 3, EstadoStock.BAJO_STOCK));

        // When - Then
        mockMvc.perform(get("/api/v1/inventario/sucursal/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].idSucursal").value(5))
                .andExpect(jsonPath("$[1].idSucursal").value(5));

        assertEquals(2, itemInventarioRepository.findByIdSucursal(5L).size());
    }

    @Test
    void testAgregarItemDuplicado() throws Exception {
        // Given
        itemInventarioRepository.save(new ItemInventario(null, 6L, 1L, 10, EstadoStock.DISPONIBLE));

        // When - Then
        mockMvc.perform(post("/api/v1/inventario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ItemInventario(null, 6L, 2L, 5, null))))
                .andExpect(status().isBadRequest());

        assertEquals(1, itemInventarioRepository.findAll().size());
    }
}