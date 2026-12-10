package com.tienda.repository;

import com.tienda.domain.DireccionEnvio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DireccionEnvioRepository extends JpaRepository<DireccionEnvio, Long> {

    List<DireccionEnvio> findByUsuarioIdUsuario(Long idUsuario);
    List<DireccionEnvio> findByUsuarioIdUsuarioOrderByIdDireccionAsc(Long idUsuario);
    Optional<DireccionEnvio> findByIdDireccionAndUsuarioIdUsuario(Long idDireccion, Long idUsuario);

}
