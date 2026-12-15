package com.tienda.repository;

import com.tienda.domain.Pedido;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PedidoRepository
        extends JpaRepository<Pedido, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.idPedido = :id")
    Optional<Pedido> bloquearPorId(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.idPedido = :id and p.idUsuario = :usuario")
    Optional<Pedido> bloquearPedidoDelCliente(Long id, Long usuario);

    List<Pedido> findByIdUsuarioOrderByFechaCreacionDesc(
            Long idUsuario
    );

    Optional<Pedido> findByIdPedidoAndIdUsuario(
            Long idPedido,
            Long idUsuario
    );
}
