package com.tienda.controller;

import com.tienda.domain.Talla;
import com.tienda.service.InventarioService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/inventario")
@RequiredArgsConstructor
public class InventarioController {
    private static final String LISTADO = "redirect:/admin/inventario";
    private final InventarioService inventario;
    private final MessageSource mensajes;

    @GetMapping
    public String listar(Model modelo) {
        modelo.addAttribute("registros", inventario.listado());
        modelo.addAttribute("tallas", Talla.OPCIONES);
        modelo.addAttribute("seccionCatalogo", "prendas");
        return "inventario/listado";
    }

    @PostMapping("/{prenda}/guardar")
    public String guardar(@PathVariable Long prenda, @RequestParam String talla, @RequestParam int cantidad,
            RedirectAttributes atributos, Locale idioma) {
        try {
            inventario.guardar(prenda, talla, cantidad);
            mensaje(atributos, idioma, "todoOk", "inventario.guardado");
        } catch (IllegalArgumentException ex) {
            mensaje(atributos, idioma, "error", ex.getMessage());
        }
        return LISTADO;
    }

    @PostMapping("/{prenda}/eliminar")
    public String eliminar(@PathVariable Long prenda, @RequestParam String talla,
            RedirectAttributes atributos, Locale idioma) {
        try {
            inventario.eliminar(prenda, talla);
            mensaje(atributos, idioma, "todoOk", "inventario.eliminado");
        } catch (IllegalArgumentException ex) {
            mensaje(atributos, idioma, "error", ex.getMessage());
        } catch (DataIntegrityViolationException ex) {
            mensaje(atributos, idioma, "error", "inventario.asociado");
        }
        return LISTADO;
    }

    private void mensaje(RedirectAttributes atributos, Locale idioma, String tipo, String clave) {
        atributos.addFlashAttribute(tipo, mensajes.getMessage(clave, null, idioma));
    }
}
