package com.tienda.controller;

import com.tienda.service.CarritoService;
import com.tienda.service.ListaDeseosService;
import com.tienda.service.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/listadeseos")
@RequiredArgsConstructor
public class ListaDeseosController {

    private static final String LISTADO = "redirect:/listadeseos/listado";
    private final ListaDeseosService servicio;
    private final CarritoService carritoService;

    @GetMapping("/listado")
    public String listar(@AuthenticationPrincipal UsuarioAutenticado usuario, Model modelo) {
        modelo.addAttribute("deseos", servicio.listar(usuario.getIdUsuario()));
        return "listadeseos/listado";
    }

    @PostMapping("/agregar")
    public String agregar(@AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam Long idPrenda, @RequestParam(defaultValue = "M") String talla) {
        servicio.agregar(usuario.getIdUsuario(), idPrenda, talla);
        return LISTADO;
    }

    @PostMapping("/mover/{id}")
    public String moverAlCarrito(@AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Long id, @RequestParam Long idPrenda, @RequestParam String talla) {
        carritoService.agregar(usuario.getIdUsuario(), idPrenda, talla);
        servicio.eliminar(usuario.getIdUsuario(), id);
        return "redirect:/carrito/listado";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable Long id) {
        servicio.eliminar(usuario.getIdUsuario(), id);
        return LISTADO;
    }
}
