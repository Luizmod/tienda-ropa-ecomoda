package com.tienda.controller;

import com.tienda.dto.ActualizarEstadoRequest;
import com.tienda.dto.SeguimientoVista;
import com.tienda.service.SeguimientoPedidoService;
import com.tienda.service.UsuarioAutenticado;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos/{idPedido}/seguimiento")
public class SeguimientoPedidoController {

    private final SeguimientoPedidoService servicio;

    public SeguimientoPedidoController(SeguimientoPedidoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<SeguimientoVista> historial(
            @PathVariable Long idPedido,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servicio.historial(idPedido, usuario.getIdUsuario());
    }

    @PatchMapping
    public SeguimientoVista actualizar(
            @PathVariable Long idPedido,
            @Valid @RequestBody ActualizarEstadoRequest request) {
        return servicio.cambiarEstado(idPedido, request);
    }
}
