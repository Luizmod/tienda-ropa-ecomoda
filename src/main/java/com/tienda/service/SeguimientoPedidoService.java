package com.tienda.service;

import com.tienda.domain.Pedido;
import com.tienda.domain.Pedido.Estado;
import com.tienda.domain.SeguimientoPedido;

import com.tienda.dto.ActualizarEstadoRequest;
import com.tienda.dto.SeguimientoVista;

import com.tienda.repository.PedidoRepository;
import com.tienda.repository.SeguimientoPedidoRepository;

import java.util.List;
import java.util.ArrayList;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SeguimientoPedidoService {

    private final PedidoRepository pedidos;
    private final SeguimientoPedidoRepository seguimientos;
    private final PedidoService gestionPedidos;

    public SeguimientoPedidoService(
            PedidoRepository pedidos,
            SeguimientoPedidoRepository seguimientos,
            PedidoService gestionPedidos) {

        this.pedidos = pedidos;
        this.seguimientos = seguimientos;
        this.gestionPedidos = gestionPedidos;
    }

    // Consultar el historial de seguimiento de un pedido
    @Transactional(readOnly = true)
    public List<SeguimientoVista> historial(
            Long idPedido,
            Long idUsuario) {

        Pedido pedido = pedidos.findByIdPedidoAndIdUsuario(idPedido, idUsuario)
                .orElseThrow(SeguimientoPedidoService::pedidoNoEncontrado);
        var registros = seguimientos
                .findByPedidoIdPedidoOrderByFechaAscIdSeguimientoAsc(
                        idPedido
                )
                .stream()
                .map(SeguimientoVista::de)
                .toList();
        if (registros.stream().anyMatch(registro -> registro.estado() == Estado.PENDIENTE)) {
            return registros;
        }
        // Los pedidos anteriores al historial ya guardaban su fecha de creación.
        var historial = new ArrayList<SeguimientoVista>(registros.size() + 1);
        historial.add(new SeguimientoVista(null, idPedido, Estado.PENDIENTE, pedido.getFechaCreacion()));
        historial.addAll(registros);
        return List.copyOf(historial);
    }

    @Transactional(readOnly = true)
    public Page<Pedido> listarPedidos(Pageable pagina) {
        return pedidos.findAll(pagina);
    }

    @Transactional(readOnly = true)
    public Pedido consultarPedido(Long idPedido) {
        return pedidos.findById(idPedido).orElseThrow(SeguimientoPedidoService::pedidoNoEncontrado);
    }

    public List<Estado> estadosPermitidos(Estado actual) {
        return switch (actual) {
            case PENDIENTE -> List.of(Estado.PROCESANDO, Estado.CANCELADO);
            case PROCESANDO -> List.of(Estado.ENVIADO, Estado.CANCELADO);
            case ENVIADO -> List.of(Estado.ENTREGADO);
            case ENTREGADO, CANCELADO -> List.of();
        };
    }

    // Actualizar el estado de un pedido
    @Transactional
    public SeguimientoVista cambiarEstado(
            Long idPedido,
            ActualizarEstadoRequest request) {

        Pedido pedido = pedidos.bloquearPorId(idPedido)
                .orElseThrow(SeguimientoPedidoService::pedidoNoEncontrado);
        Estado nuevo = request.estado();
        if (nuevo == null || !estadosPermitidos(pedido.getEstado()).contains(nuevo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Transicion de estado no permitida"
            );
        }

        // Actualizar el estado del pedido
        if (nuevo == Estado.CANCELADO) {
            gestionPedidos.devolverInventario(idPedido);
        }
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

    private static ResponseStatusException pedidoNoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado");
    }
}
