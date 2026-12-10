package com.tienda.repository;

import com.tienda.domain.ListaDeseos;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListaDeseosRepository extends JpaRepository<ListaDeseos, Long> {
    List<ListaDeseos> findByUsuarioIdUsuario(Long idUsuario);
    Optional<ListaDeseos> findByUsuarioIdUsuarioAndPrendaIdPrendaAndTalla(Long idUsuario, Long idPrenda, String talla);
    void deleteByIdDeseoAndUsuarioIdUsuario(Long idDeseo, Long idUsuario);
}
