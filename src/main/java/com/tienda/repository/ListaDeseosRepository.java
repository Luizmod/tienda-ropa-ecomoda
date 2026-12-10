package com.tienda.repository;

import com.tienda.domain.ListaDeseos;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ListaDeseosRepository extends JpaRepository<ListaDeseos, Long> {
    List<ListaDeseos> findByUsuarioIdUsuario(Long idUsuario);
    Optional<ListaDeseos> findByIdDeseoAndUsuarioIdUsuario(Long idDeseo, Long idUsuario);
    boolean existsByUsuarioIdUsuarioAndPrendaIdPrenda(Long idUsuario, Long idPrenda);
    void deleteByUsuarioIdUsuarioAndPrendaIdPrenda(Long idUsuario, Long idPrenda);
    void deleteByIdDeseoAndUsuarioIdUsuario(Long idDeseo, Long idUsuario);

    @Query("select distinct d.prenda.idPrenda from ListaDeseos d where d.usuario.idUsuario = :idUsuario")
    Set<Long> prendasGuardadas(Long idUsuario);
}
