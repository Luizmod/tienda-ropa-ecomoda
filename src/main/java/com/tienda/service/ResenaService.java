package com.tienda.service;

import com.tienda.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ResenaService {
    private final JdbcClient jdbc;
    private final UsuarioRepository usuarios;

    public List<Resena> listar(Long prenda) {
        return jdbc.sql("""
                SELECT id_resena, id_usuario, calificacion, comentario, fecha
                FROM resena WHERE id_prenda = :prenda ORDER BY fecha DESC, id_resena DESC
                """).param("prenda", prenda).query((fila, numero) -> new Resena(fila.getLong("id_resena"),
                fila.getLong("id_usuario"), fila.getInt("calificacion"), fila.getString("comentario"),
                fila.getObject("fecha", LocalDateTime.class))).list();
    }

    public boolean compro(Long usuario, Long prenda) {
        return jdbc.sql("""
                SELECT COUNT(*) FROM pedido p JOIN pedido_detalle d ON d.id_pedido = p.id_pedido
                WHERE p.id_usuario = :usuario AND d.id_prenda = :prenda AND p.estado <> 'CANCELADO'
                """).param("usuario", usuario).param("prenda", prenda).query(Long.class).single() > 0;
    }

    @Transactional
    public void publicar(Long usuario, Long prenda, int calificacion, String comentario) {
        String texto = validar(calificacion, comentario);
        usuarios.bloquearPorId(usuario).orElseThrow(ResenaService::prohibido);
        if (!compro(usuario, prenda)) {
            throw prohibido();
        }
        var existente = jdbc.sql("SELECT id_resena FROM resena WHERE id_usuario = :usuario AND id_prenda = :prenda")
                .param("usuario", usuario).param("prenda", prenda).query(Long.class).optional();
        if (existente.isPresent()) {
            throw new IllegalArgumentException("resena.duplicada");
        }
        jdbc.sql("""
                INSERT INTO resena (id_usuario, id_prenda, calificacion, comentario)
                VALUES (:usuario, :prenda, :calificacion, :comentario)
                """).param("usuario", usuario).param("prenda", prenda)
                .param("calificacion", calificacion).param("comentario", texto).update();
    }

    @Transactional
    public void modificar(Long usuario, Long prenda, Long resena, int calificacion, String comentario) {
        String texto = validar(calificacion, comentario);
        jdbc.sql("""
                SELECT id_resena FROM resena
                WHERE id_resena = :resena AND id_prenda = :prenda AND id_usuario = :usuario FOR UPDATE
                """).param("resena", resena).param("prenda", prenda).param("usuario", usuario)
                .query(Long.class).optional().orElseThrow(ResenaService::prohibido);
        jdbc.sql("""
                UPDATE resena SET calificacion = :calificacion, comentario = :comentario
                WHERE id_resena = :resena AND id_prenda = :prenda AND id_usuario = :usuario
                """).param("resena", resena).param("prenda", prenda).param("usuario", usuario)
                .param("calificacion", calificacion).param("comentario", texto).update();
    }

    @Transactional
    public void eliminar(Long usuario, Long prenda, Long resena, boolean administrador) {
        int cambios = jdbc.sql("""
                DELETE FROM resena WHERE id_resena = :resena AND id_prenda = :prenda
                    AND (id_usuario = :usuario OR :administrador)
                """).param("resena", resena).param("prenda", prenda).param("usuario", usuario)
                .param("administrador", administrador).update();
        validarAcceso(cambios);
    }

    private static String validar(int calificacion, String comentario) {
        String texto = comentario == null ? "" : comentario.strip();
        if (calificacion < 0 || calificacion > 5 || texto.isEmpty() || texto.length() > 500) {
            throw new IllegalArgumentException("resena.invalida");
        }
        return texto;
    }

    private static void validarAcceso(int cambios) {
        if (cambios != 1) {
            throw prohibido();
        }
    }

    private static ResponseStatusException prohibido() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    public record Resena(Long id, Long usuario, int calificacion, String comentario, LocalDateTime fecha) {
    }
}
