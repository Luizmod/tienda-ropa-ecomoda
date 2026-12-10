package com.tienda.controller;

import com.tienda.service.PedidoService;
import com.tienda.service.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/perfil/ordenes")
@RequiredArgsConstructor
public class PedidoController {
    private final PedidoService pedidos;

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model modelo) {
        modelo.addAttribute("ordenes", pedidos.listar(usuario.getIdUsuario()));
        return "pedido/listado";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario, Model modelo) {
        modelo.addAttribute("orden", pedidos.consultar(usuario.getIdUsuario(), id));
        return "pedido/detalle";
    }
}
