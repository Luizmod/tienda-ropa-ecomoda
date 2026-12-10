package com.tienda.service;

import com.tienda.domain.ListaDeseos;
import com.tienda.repository.ListaDeseosRepository;
import com.tienda.repository.PrendaRepository;
import com.tienda.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ListaDeseosService {

    private final ListaDeseosRepository listaDeseosRepository;
    private final PrendaRepository prendaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<ListaDeseos> listar(Long idUsuario) {
        return listaDeseosRepository.findByUsuarioIdUsuario(idUsuario);
    }

    @Transactional
    public void agregar(Long idUsuario, Long idPrenda, String talla) {
        if (listaDeseosRepository.findByUsuarioIdUsuarioAndPrendaIdPrendaAndTalla(idUsuario, idPrenda, talla).isEmpty()) {
            ListaDeseos item = new ListaDeseos();
            item.setUsuario(usuarioRepository.getReferenceById(idUsuario));
            item.setPrenda(prendaRepository.getReferenceById(idPrenda));
            item.setTalla(talla);
            listaDeseosRepository.save(item);
        }
    }

    @Transactional
    public void eliminar(Long idUsuario, Long idDeseo) {
        listaDeseosRepository.deleteByIdDeseoAndUsuarioIdUsuario(idDeseo, idUsuario);
    }
}
