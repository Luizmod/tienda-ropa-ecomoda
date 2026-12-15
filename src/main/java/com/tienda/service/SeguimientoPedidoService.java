package com.tienda.service;

import com.tienda.domain.Pedido;
import com.tienda.domain.SeguimientoPedido;

import com.tienda.dto.ActualizarEstadoRequest;
import com.tienda.dto.SeguimientoVista;

import com.tienda.repository.PedidoRepository;
import com.tienda.repository.SeguimientoPedidoRepository;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SeguimientoPedidoService {

    private final PedidoRepository pedidos;

    private final SeguimientoPedidoRepository seguimientos;

    public SeguimientoPedidoService(
            PedidoRepository pedidos,
            SeguimientoPedidoRepository seguimientos) {

        this.pedidos = pedidos;
        this.seguimientos = seguimientos;
    }

    @Transactional(readOnly = true)
    public List<SeguimientoVista> historial(
            Long idPedido,
            Long idUsuario) {

        if (pedidos.findByIdPedidoAndIdUsuario(
                idPedido,
                idUsuario).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Pedido no encontrado"
            );
        }

        return seguimientos
                .findByPedidoIdPedidoOrderByFechaAscIdSeguimientoAsc(
                        idPedido
                )
                .stream()
                .map(SeguimientoVista::de)
                .toList();
    }

    @Transactional
    public SeguimientoVista cambiarEstado(
            Long idPedido,
            ActualizarEstadoRequest request) {

        Pedido pedido = pedidos.findById(idPedido)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Pedido no encontrado"
                        )
                );

        Pedido.Estado actual = pedido.getEstado();

        Pedido.Estado nuevo = request.estado();

        boolean valido = switch (actual) {

            case PENDIENTE ->
                nuevo == Pedido.Estado.CONFIRMADO
                || nuevo == Pedido.Estado.CANCELADO;

            case CONFIRMADO ->
                nuevo == Pedido.Estado.PREPARANDO
                || nuevo == Pedido.Estado.CANCELADO;

            case PREPARANDO ->
                nuevo == Pedido.Estado.ENVIADO;

            case ENVIADO ->
                nuevo == Pedido.Estado.ENTREGADO;

            case ENTREGADO, CANCELADO -> false;
        };

        if (!valido) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Transicion de estado no permitida"
            );
        }

        pedido.setEstado(nuevo);

        SeguimientoPedido seguimiento =
                new SeguimientoPedido();

        seguimiento.setPedido(pedido);
        seguimiento.setEstado(nuevo);
        seguimiento.setDetalle(request.detalle());

        return SeguimientoVista.de(
                seguimientos.save(seguimiento)
        );
    }
}
