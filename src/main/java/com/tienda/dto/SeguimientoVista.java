package com.tienda.dto;

import com.tienda.domain.Pedido;
import com.tienda.domain.SeguimientoPedido;

import java.time.LocalDateTime;

public record SeguimientoVista(

    Long idSeguimiento,
    Long idPedido,
    Pedido.Estado estado,
    String detalle,
    LocalDateTime fecha

) {

    public static SeguimientoVista de(
            SeguimientoPedido seguimiento) {

        return new SeguimientoVista(
                seguimiento.getIdSeguimiento(),
                seguimiento.getPedido().getIdPedido(),
                seguimiento.getEstado(),
                seguimiento.getDetalle(),
                seguimiento.getFecha()
        );
    }
}
