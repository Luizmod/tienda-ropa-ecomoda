package com.tienda.repository;

import com.tienda.domain.Inventario;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface InventarioRepository extends JpaRepository<Inventario, Long> {
    @EntityGraph(attributePaths = "prenda")
    List<Inventario> findAllByOrderByPrendaNombreAscTallaAsc();

    Optional<Inventario> findByPrendaIdPrendaAndTalla(Long idPrenda, String talla);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Inventario i where i.prenda.idPrenda = :prenda and i.talla = :talla")
    Optional<Inventario> bloquearVariante(Long prenda, String talla);

    @EntityGraph(attributePaths = "prenda")
    List<Inventario> findByIdInventarioInOrderByIdInventarioAsc(Collection<Long> ids);

    @EntityGraph(attributePaths = "prenda")
    Optional<Inventario> findByIdInventario(Long idInventario);

    List<Inventario> findByPrendaIdPrendaOrderByTallaAsc(Long idPrenda);

    List<Inventario> findByPrendaIdPrendaInAndCantidadGreaterThanOrderByTallaAsc(
            Collection<Long> prendas, int cantidad);
}
