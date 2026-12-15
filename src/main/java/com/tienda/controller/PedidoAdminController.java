package com.tienda.controller;

import com.tienda.domain.Pedido.Estado;
import com.tienda.dto.ActualizarEstadoRequest;
import com.tienda.service.SeguimientoPedidoService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/pedidos")
@RequiredArgsConstructor
public class PedidoAdminController {
    private final SeguimientoPedidoService seguimiento;
    private final MessageSource mensajes;

    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int pagina, Model modelo) {
        modelo.addAttribute("pedidos", seguimiento.listarPedidos(PageRequest.of(Math.max(0, pagina), 20,
                Sort.by(Sort.Direction.DESC, "fechaCreacion", "idPedido"))));
        return "pedido/admin-listado";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model modelo) {
        var pedido = seguimiento.consultarPedido(id);
        modelo.addAttribute("pedido", pedido);
        modelo.addAttribute("estados", seguimiento.estadosPermitidos(pedido.getEstado()));
        return "pedido/admin-detalle";
    }

    @PostMapping("/{id}/estado")
    public String actualizar(@PathVariable Long id, @RequestParam Estado estado,
            Locale idioma, RedirectAttributes flash) {
        try {
            seguimiento.cambiarEstado(id, new ActualizarEstadoRequest(estado));
            flash.addFlashAttribute("todoOk", mensajes.getMessage("pedido.estadoActualizado", null, idioma));
        } catch (ResponseStatusException ex) {
            if (!ex.getStatusCode().equals(HttpStatus.CONFLICT)) {
                throw ex;
            }
            flash.addFlashAttribute("error", mensajes.getMessage("pedido.transicionInvalida", null, idioma));
        }
        return "redirect:/admin/pedidos/" + id;
    }
}
