package com.tienda.controller;

import com.tienda.service.CarritoService;
import com.tienda.service.CarritoService.CarritoException;
import com.tienda.service.ListaDeseosService;
import com.tienda.service.UsuarioAutenticado;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/listadeseos")
@RequiredArgsConstructor
public class ListaDeseosController {

    private static final String LISTADO = "redirect:/listadeseos/listado";
    private final ListaDeseosService servicio;
    private final CarritoService carritoService;
    private final MessageSource mensajes;

    @GetMapping("/listado")
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model modelo) {
        modelo.addAttribute("deseos", servicio.listar(usuario.getIdUsuario()));
        return "listadeseos/listado";
    }

    @PostMapping("/actualizar")
    public String actualizar(@AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam Long idPrenda, @RequestParam boolean guardar, @RequestParam String origen,
            @RequestParam(required = false) Long categoria, RedirectAttributes atributos, Locale idioma) {
        servicio.actualizar(usuario.getIdUsuario(), idPrenda, guardar);
        String mensaje = guardar ? "deseos.agregado" : "deseos.retirado";
        atributos.addFlashAttribute("todoOk", mensajes.getMessage(mensaje, null, idioma));
        if ("ficha".equals(origen)) {
            return "redirect:/catalogo/prenda/" + idPrenda;
        }
        if (categoria != null) {
            atributos.addAttribute("categoria", categoria);
        }
        return "redirect:/catalogo/listado";
    }

    @PostMapping("/mover/{id}")
    public String moverAlCarrito(@AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id, @RequestParam String talla, RedirectAttributes atributos, Locale idioma) {
        Long cliente = usuario.getIdUsuario();
        try {
            carritoService.agregar(cliente, servicio.consultarPrenda(cliente, id), talla, 1);
        } catch (CarritoException ex) {
            atributos.addFlashAttribute("error", mensajes.getMessage(ex.getMessage(), null, idioma));
            return LISTADO;
        }
        atributos.addFlashAttribute("todoOk", mensajes.getMessage("carrito.agregado", null, idioma));
        return "redirect:/carrito/listado";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id) {
        servicio.eliminar(usuario.getIdUsuario(), id);
        return LISTADO;
    }
}
