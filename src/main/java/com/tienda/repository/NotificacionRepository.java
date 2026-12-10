package com.tienda.repository;

import com.tienda.domain.Notificacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findByIdUsuarioOrderByFechaDesc(Long idUsuario);
}
