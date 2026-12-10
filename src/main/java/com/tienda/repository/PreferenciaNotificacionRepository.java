package com.tienda.repository;

import com.tienda.domain.PreferenciaNotificacion;
import com.tienda.domain.PreferenciaNotificacionId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreferenciaNotificacionRepository extends JpaRepository<PreferenciaNotificacion, PreferenciaNotificacionId> {

    List<PreferenciaNotificacion> findByIdIdUsuario(Long idUsuario);
}
