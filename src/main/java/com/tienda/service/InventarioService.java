package com.tienda.service;

import com.tienda.domain.Inventario;
import com.tienda.domain.Prenda;
import com.tienda.domain.Talla;
import com.tienda.repository.InventarioRepository;
import com.tienda.repository.PrendaRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventarioService {
    private final InventarioRepository inventario;
    private final PrendaRepository prendas;

    public List<Existencias> listado() {
        var porPrenda = inventario.findAllByOrderByPrendaNombreAscTallaAsc().stream()
                .collect(Collectors.groupingBy(variante -> variante.getPrenda().getIdPrenda()));
        return prendas.findAllByOrderByNombreAsc().stream()
                .map(prenda -> existencias(prenda, porPrenda.getOrDefault(prenda.getIdPrenda(), List.of())))
                .toList();
    }

    public Existencias consultar(Long id) {
        var prenda = prendas.findById(id).orElseThrow(InventarioService::prendaInexistente);
        return existencias(prenda, inventario.findByPrendaIdPrendaOrderByTallaAsc(id));
    }

    @Transactional
    public void guardar(Long id, String talla, int cantidad) {
        if (!Talla.valida(talla) || cantidad < 0) {
            throw new IllegalArgumentException("inventario.invalido");
        }
        String normalizada = Talla.normalizar(talla);
        Prenda prenda = prendas.bloquearPorId(id).orElseThrow(InventarioService::prendaInexistente);
        var variante = inventario.bloquearVariante(id, normalizada)
                .orElseGet(() -> new Inventario(prenda, normalizada));
        variante.actualizarCantidad(cantidad);
        inventario.save(variante);
    }

    @Transactional
    public void eliminar(Long id, String talla) {
        if (!Talla.valida(talla)) {
            throw new IllegalArgumentException("inventario.invalido");
        }
        prendas.bloquearPorId(id).orElseThrow(InventarioService::prendaInexistente);
        var variante = inventario.bloquearVariante(id, Talla.normalizar(talla))
                .orElseThrow(() -> new IllegalArgumentException("inventario.talla.inexistente"));
        inventario.delete(variante);
    }

    private Existencias existencias(Prenda prenda, List<Inventario> variantes) {
        var cantidades = new LinkedHashMap<String, Integer>();
        for (String talla : Talla.OPCIONES) {
            variantes.stream().filter(variante -> talla.equals(Talla.normalizar(variante.getTalla()))).findFirst()
                    .ifPresent(variante -> cantidades.put(talla, variante.getCantidad()));
        }
        return new Existencias(prenda, cantidades);
    }

    private static ResponseStatusException prendaInexistente() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    public record Existencias(Prenda prenda, Map<String, Integer> cantidades) {
        public boolean disponible() {
            return tallaInicial() != null;
        }

        public String tallaInicial() {
            return cantidades.entrySet().stream().filter(talla -> talla.getValue() > 0)
                    .map(Map.Entry::getKey).findFirst().orElse(null);
        }
    }
}
