package com.tienda.service;

import com.tienda.domain.ListaDeseos;
import com.tienda.domain.Inventario;
import com.tienda.domain.Prenda;
import com.tienda.repository.InventarioRepository;
import com.tienda.repository.ListaDeseosRepository;
import com.tienda.repository.PrendaRepository;
import com.tienda.repository.UsuarioRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ListaDeseosService {

    private final ListaDeseosRepository listaDeseosRepository;
    private final PrendaRepository prendaRepository;
    private final UsuarioRepository usuarioRepository;
    private final InventarioRepository inventario;

    @Transactional(readOnly = true)
    public List<Deseo> listar(Long idUsuario) {
        var deseos = listaDeseosRepository.findByUsuarioIdUsuario(idUsuario);
        if (deseos.isEmpty()) {
            return List.of();
        }
        var prendas = deseos.stream().map(deseo -> deseo.getPrenda().getIdPrenda()).distinct().toList();
        var tallas = inventario.findByPrendaIdPrendaInAndCantidadGreaterThanOrderByTallaAsc(prendas, 0).stream()
                .collect(Collectors.groupingBy(variante -> variante.getPrenda().getIdPrenda(),
                        Collectors.mapping(Inventario::getTalla, Collectors.toList())));
        return deseos.stream().map(deseo -> new Deseo(deseo.getIdDeseo(), deseo.getPrenda(), deseo.getTalla(),
                tallas.getOrDefault(deseo.getPrenda().getIdPrenda(), List.of()))).toList();
    }

    @Transactional(readOnly = true)
    public Set<Long> prendasGuardadas(Long idUsuario) {
        return listaDeseosRepository.prendasGuardadas(idUsuario);
    }

    @Transactional(readOnly = true)
    public Long consultarPrenda(Long idUsuario, Long idDeseo) {
        return listaDeseosRepository.findByIdDeseoAndUsuarioIdUsuario(idDeseo, idUsuario)
                .map(deseo -> deseo.getPrenda().getIdPrenda())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public void actualizar(Long idUsuario, Long idPrenda, boolean guardar) {
        var usuario = usuarioRepository.bloquearPorId(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!guardar) {
            listaDeseosRepository.deleteByUsuarioIdUsuarioAndPrendaIdPrenda(idUsuario, idPrenda);
        } else if (!listaDeseosRepository.existsByUsuarioIdUsuarioAndPrendaIdPrenda(idUsuario, idPrenda)) {
            ListaDeseos item = new ListaDeseos();
            item.setUsuario(usuario);
            item.setPrenda(prendaRepository.findById(idPrenda)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
            // La talla se elige al agregar al carrito. Los deseos anteriores conservan su talla.
            item.setTalla("");
            listaDeseosRepository.save(item);
        }
    }

    @Transactional
    public void eliminar(Long idUsuario, Long idDeseo) {
        listaDeseosRepository.deleteByIdDeseoAndUsuarioIdUsuario(idDeseo, idUsuario);
    }

    public record Deseo(Long idDeseo, Prenda prenda, String talla, List<String> tallasDisponibles) {
    }
}
