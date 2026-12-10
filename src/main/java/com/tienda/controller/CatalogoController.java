package com.tienda.controller;

import com.tienda.service.InventarioService;
import com.tienda.service.ListaDeseosService;
import com.tienda.service.ResenaService;
import com.tienda.service.ResenaService.Resena;
import com.tienda.service.UsuarioAutenticado;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class CatalogoController {
    private final InventarioService inventario;
    private final ListaDeseosService deseos;
    private final ResenaService resenas;
    private final MessageSource mensajes;

    @GetMapping("/catalogo/listado")
    public String catalogo(@RequestParam(required = false) Long categoria,
            @AuthenticationPrincipal UsuarioAutenticado usuario, Model modelo) {
        var prendas = inventario.listado();
        if (categoria != null) {
            prendas = prendas.stream().filter(registro -> registro.prenda().getCategoria() != null
                    && categoria.equals(registro.prenda().getCategoria().getIdCategoria())).toList();
            modelo.addAttribute("categoriaId", categoria);
            prendas.stream().findFirst().ifPresent(registro ->
                    modelo.addAttribute("categoriaNombre", registro.prenda().getCategoria().getNombre()));
        }
        modelo.addAttribute("prendas", prendas);
        modelo.addAttribute("prendasGuardadas", prendasGuardadas(usuario));
        return "carrito/catalogo";
    }

    @GetMapping("/catalogo/prenda/{prenda}")
    public String ficha(@PathVariable Long prenda, @AuthenticationPrincipal UsuarioAutenticado usuario,
            Model modelo) {
        var registro = inventario.consultar(prenda);
        var opiniones = resenas.listar(prenda);
        Long cliente = usuario == null ? null : usuario.getIdUsuario();
        boolean propia = opiniones.stream().anyMatch(opinion -> Objects.equals(opinion.usuario(), cliente));
        modelo.addAttribute("registro", registro);
        modelo.addAttribute("prendasGuardadas", prendasGuardadas(usuario));
        modelo.addAttribute("resenas", opiniones);
        modelo.addAttribute("promedio", opiniones.stream().mapToInt(Resena::calificacion).average().orElse(0));
        modelo.addAttribute("idUsuario", cliente);
        modelo.addAttribute("puedePublicar", !propia && tieneRol(usuario, "CLIENTE") && resenas.compro(cliente, prenda));
        modelo.addAttribute("tieneResena", propia);
        modelo.addAttribute("esAdministrador", tieneRol(usuario, "ADMIN"));
        return "carrito/ficha";
    }

    @PostMapping("/resena/{prenda}")
    public String publicar(@PathVariable Long prenda, @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam int calificacion, @RequestParam String comentario, RedirectAttributes atributos,
            Locale idioma) {
        return cambiar(prenda, atributos, idioma, "resena.publicada",
                () -> resenas.publicar(usuario.getIdUsuario(), prenda, calificacion, comentario));
    }

    @PostMapping("/resena/{prenda}/{resena}/modificar")
    public String modificar(@PathVariable Long prenda, @PathVariable Long resena,
            @AuthenticationPrincipal UsuarioAutenticado usuario, @RequestParam int calificacion,
            @RequestParam String comentario, RedirectAttributes atributos, Locale idioma) {
        return cambiar(prenda, atributos, idioma, "resena.modificada",
                () -> resenas.modificar(usuario.getIdUsuario(), prenda, resena, calificacion, comentario));
    }

    @PostMapping("/resena/{prenda}/{resena}/eliminar")
    public String eliminar(@PathVariable Long prenda, @PathVariable Long resena,
            @AuthenticationPrincipal UsuarioAutenticado usuario, RedirectAttributes atributos, Locale idioma) {
        return cambiar(prenda, atributos, idioma, "resena.eliminada",
                () -> resenas.eliminar(usuario.getIdUsuario(), prenda, resena, tieneRol(usuario, "ADMIN")));
    }

    private String cambiar(Long prenda, RedirectAttributes atributos, Locale idioma, String exito,
            Runnable operacion) {
        try {
            operacion.run();
            atributos.addFlashAttribute("todoOk", mensajes.getMessage(exito, null, idioma));
        } catch (IllegalArgumentException ex) {
            atributos.addFlashAttribute("error", mensajes.getMessage(ex.getMessage(), null, idioma));
        }
        return "redirect:/catalogo/prenda/" + prenda + "#resenas";
    }

    private boolean tieneRol(UsuarioAutenticado usuario, String rol) {
        return usuario != null && usuario.getAuthorities().stream()
                .anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_" + rol));
    }

    private Set<Long> prendasGuardadas(UsuarioAutenticado usuario) {
        return tieneRol(usuario, "CLIENTE") ? deseos.prendasGuardadas(usuario.getIdUsuario()) : Set.of();
    }
}
