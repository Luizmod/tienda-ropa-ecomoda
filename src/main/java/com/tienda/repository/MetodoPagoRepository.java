package com.tienda.repository;

import com.tienda.domain.MetodoPago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MetodoPagoRepository extends JpaRepository<MetodoPago, Long> {

    List<MetodoPago> findByUsuarioIdUsuario(Long idUsuario);
    List<MetodoPago> findByUsuarioIdUsuarioOrderByIdMetodoPagoAsc(Long idUsuario);
    Optional<MetodoPago> findByIdMetodoPagoAndUsuarioIdUsuario(Long idMetodoPago, Long idUsuario);

    List<MetodoPago> findByTipo(MetodoPago.Tipo tipo);

}
