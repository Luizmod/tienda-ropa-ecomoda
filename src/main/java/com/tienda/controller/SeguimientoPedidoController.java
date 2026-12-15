package com.tienda.controller;

import com.tienda.dto.ActualizarEstadoRequest;
import com.tienda.dto.SeguimientoVista;

import com.tienda.service.SeguimientoPedidoService;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMappin*("/api/pedidos/{idPedido}/seguimie*to")
public class SeguimientoPedid*Controller {

    private final Se*uimientoPedidoService servicio;

 *  public SeguimientoPedidoControll*r(
            SeguimientoPedidoSe*vice servicio) {

        this.ser*icio = servicio;
    }

    @GetMa*ping
    public List<SeguimientoVi*ta> historial(
            @PathVa*iable Long idPedido,
            @*equestParam Long idUsuario) {

   *    return servicio.historial(
   *            idPedido,
            *   idUsuario
        );
    }

   *// Restringir a administradores me*iante Spring Security.
    @PatchM*pping
    public SeguimientoVista *ctualizar(
            @PathVariab*e Long idPedido,
            @Vali* @RequestBody ActualizarEstadoRequ*st request) {

        return serv*cio.cambiarEstado(
               *idPedido,
                request
*       );
    }
}
