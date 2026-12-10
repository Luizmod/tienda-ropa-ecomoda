package com.tienda.service;

import com.tienda.domain.Notificacion;
import com.tienda.domain.PreferenciaNotificacion;
import com.tienda.domain.PreferenciaNotificacionId;
import com.tienda.repository.NotificacionRepository;
import com.tienda.repository.PreferenciaNotificacionRepository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificacionService {

    private static final List<String> TIPOS = List.of("PEDIDOS", "PROMOCIONES", "NOVEDADES");

    @Autowired
    private NotificacionRepository notificacionRepository;

    @Autowired
    private PreferenciaNotificacionRepository preferenciaRepository;

    @Transactional(readOnly = true)
    public List<Notificacion> listarPorUsuario(Long idUsuario) {
        return notificacionRepository.findByIdUsuarioOrderByFechaDesc(idUsuario);
    }

    @Transactional
    public void marcarComoLeida(Long idNotificacion, Long idUsuario) {
        notificacionRepository.findById(idNotificacion).ifPresent(n -> {
            if (n.getIdUsuario().equals(idUsuario) && n.getFechaLectura() == null) {
                n.setFechaLectura(LocalDateTime.now());
                notificacionRepository.save(n);
            }
        });
    }

    @Transactional(readOnly = true)
    public Map<String, Boolean> obtenerPreferencias(Long idUsuario) {
        Map<String, Boolean> mapa = new HashMap<>();
        for (String tipo : TIPOS) {
            mapa.put(tipo, true);
        }
        List<PreferenciaNotificacion> guardadas = preferenciaRepository.findByIdIdUsuario(idUsuario);
        for (PreferenciaNotificacion pref : guardadas) {
            mapa.put(pref.getId().getTipo(), pref.isActiva());
        }
        return mapa;
    }

    @Transactional
    public void guardarPreferencias(Long idUsuario, boolean pedidos, boolean promociones, boolean novedades) {
        guardarUna(idUsuario, "PEDIDOS", pedidos);
        guardarUna(idUsuario, "PROMOCIONES", promociones);
        guardarUna(idUsuario, "NOVEDADES", novedades);
    }

    @Transactional
    public void restablecerPreferencias(Long idUsuario) {
        guardarPreferencias(idUsuario, true, true, true);
    }

    private void guardarUna(Long idUsuario, String tipo, boolean activa) {
        PreferenciaNotificacionId id = new PreferenciaNotificacionId(idUsuario, tipo);
        PreferenciaNotificacion pref = new PreferenciaNotificacion();
        pref.setId(id);
        pref.setActiva(activa);
        preferenciaRepository.save(pref);
    }
}
