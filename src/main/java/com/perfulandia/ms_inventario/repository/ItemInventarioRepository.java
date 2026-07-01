package com.perfulandia.ms_inventario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.perfulandia.ms_inventario.model.ItemInventario;

@Repository
public interface ItemInventarioRepository extends JpaRepository<ItemInventario, Long> {

    Optional<ItemInventario> findByIdProducto(Long idProducto);

    List<ItemInventario> findByIdSucursal(Long idSucursal);

    boolean existsByIdProducto(Long idProducto);
}