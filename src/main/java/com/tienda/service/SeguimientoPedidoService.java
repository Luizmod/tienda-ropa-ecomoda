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

    // Consultar el historial de seguimiento de un pedido
    @Transactional(readOnly = true)
    public List<SeguimientoVista> historial(
            Long idPedido,
            Long idUsuario) {

        if (pedidos.findByIdPedidoAndIdUsuario(
                idPedido, idUsuario).isEmpty()) {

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

    // Actualizar el estado de un pedido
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

        // Validar las transiciones permitidas
        boolean valido = switch (actual) {

            case PENDIENTE ->
                nuevo == Pedido.Estado.PROCESANDO
                || nuevo == Pedido.Estado.CANCELADO;

            case PROCESANDO ->
                nuevo == Pedido.Estado.ENVIADO
                || nuevo == Pedido.Estado.CANCELADO;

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

        // Actualizar el estado del pedido
        pedido.setEstado(nuevo);
        pedidos.save(pedido);

        // Registrar el cambio en el historial
        SeguimientoPedido seguimiento =
                new SeguimientoPedido();

        seguimiento.setPedido(pedido);
        seguimiento.setEstado(nuevo);

        seguimiento = seguimientos.save(seguimiento);

        return SeguimientoVista.de(seguimiento);
    }
}
