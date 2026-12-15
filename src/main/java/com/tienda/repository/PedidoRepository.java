package com.tienda.repository;

import com.tienda.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository
        extends JpaRepository<Pedido, Long> {

    List<Pedido> findByIdUsuarioOrderByFechaCreacionDesc(
            Long idUsuario
    );

    Optional<Pedido> findByIdPedidoAndIdUsuario(
            Long idPedido,
            Long idUsuario
    );
}
