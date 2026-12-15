package com.tienda.repository;

import com.tienda.domain.SeguimientoPedido;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SeguimientoPedidoRepository
        extends JpaRepository<SeguimientoPedido, Long> {

    List<SeguimientoPedido>
            findByPedidoIdPedidoOrderByFechaAscIdSeguimientoAsc(
                    Long idPedido
            );
}
