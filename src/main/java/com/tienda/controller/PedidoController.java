package com.tienda.controller;

import com.tienda.service.PedidoService;
import com.tienda.service.SeguimientoPedidoService;
import com.tienda.service.CarritoService.CarritoException;
import com.tienda.service.UsuarioAutenticado;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/perfil/ordenes")
@RequiredArgsConstructor
public class PedidoController {
    private final PedidoService pedidos;
    private final SeguimientoPedidoService seguimiento;
    private final MessageSource mensajes;

    @GetMapping
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model modelo) {
        modelo.addAttribute("ordenes", pedidos.listar(usuario.getIdUsuario()));
        return "pedido/listado";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario, Model modelo) {
        modelo.addAttribute("orden", pedidos.consultar(usuario.getIdUsuario(), id));
        modelo.addAttribute("opciones", pedidos.opciones(usuario.getIdUsuario()));
        modelo.addAttribute("historial", seguimiento.historial(id, usuario.getIdUsuario()));
        return "pedido/detalle";
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam Long direccion, @RequestParam Long metodo, Locale idioma, RedirectAttributes flash) {
        try {
            pedidos.editar(usuario.getIdUsuario(), id, direccion, metodo);
            flash.addFlashAttribute("todoOk", mensajes.getMessage("pedido.editado", null, idioma));
        } catch (CarritoException e) {
            flash.addFlashAttribute("error", mensajes.getMessage(e.getMessage(), null, idioma));
        }
        return "redirect:/perfil/ordenes/" + id;
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado usuario,
            Locale idioma, RedirectAttributes flash) {
        try {
            pedidos.cancelar(usuario.getIdUsuario(), id);
            flash.addFlashAttribute("todoOk", mensajes.getMessage("pedido.cancelado", null, idioma));
        } catch (CarritoException e) {
            flash.addFlashAttribute("error", mensajes.getMessage(e.getMessage(), null, idioma));
        }
        return "redirect:/perfil/ordenes/" + id;
    }
}
