package com.tienda.controller;

import com.tienda.domain.Categoria;
import com.tienda.service.InventarioService;
import com.tienda.service.InventarioService.Existencias;
import com.tienda.service.PromocionesService;
import java.util.Comparator;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class IndexController {
    private static final int MAX_DESTACADAS = 5;
    private final PromocionesService promociones;
    private final InventarioService inventario;

    @GetMapping("/")
    public String listado(Model modelo) {
        var prendas = inventario.listado();
        var destacadas = prendas.stream().sorted(Comparator.comparing(Existencias::disponible).reversed())
                .limit(MAX_DESTACADAS).toList();
        var categorias = prendas.stream().map(registro -> registro.prenda().getCategoria())
                .filter(Objects::nonNull).distinct().sorted(Comparator.comparing(Categoria::getNombre)).toList();
        modelo.addAttribute("destacadas", destacadas);
        modelo.addAttribute("categorias", categorias);
        modelo.addAttribute("promociones", promociones.listarVigentes());
        return "index";
    }

}
