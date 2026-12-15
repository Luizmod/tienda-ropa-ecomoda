package com.tienda.service;

import com.tienda.domain.Cupon;
import com.tienda.domain.Inventario;
import com.tienda.domain.MetodoPago.Tipo;
import com.tienda.domain.Pedido;
import com.tienda.domain.Pedido.Estado;
import com.tienda.service.CarritoService.CarritoException;
import com.tienda.repository.DireccionEnvioRepository;
import com.tienda.repository.InventarioRepository;
import com.tienda.repository.LineaCarritoRepository;
import com.tienda.repository.MetodoPagoRepository;
import com.tienda.repository.PedidoRepository;
import com.tienda.repository.PrendaRepository;
import com.tienda.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PedidoService {
    private final LineaCarritoRepository lineas;
    private final InventarioRepository inventario;
    private final PrendaRepository prendas;
    private final UsuarioRepository usuarios;
    private final DireccionEnvioRepository direcciones;
    private final MetodoPagoRepository metodos;
    private final PedidoRepository pedidos;
    private final CuponService cupones;
    private final JdbcClient jdbc;

    @Transactional(readOnly = true)
    public List<Resumen> listar(Long usuario) {
        return jdbc.sql("""
                SELECT id_pedido, fecha, estado, total FROM pedido
                WHERE id_usuario = :usuario ORDER BY fecha DESC, id_pedido DESC
                """).param("usuario", usuario).query(PedidoService::resumen).list();
    }

    @Transactional(readOnly = true)
    public Orden consultar(Long usuario, Long id) {
        var datos = jdbc.sql("""
                SELECT id_pedido, fecha, estado, total, id_direccion, id_metodo_pago FROM pedido
                WHERE id_pedido = :id AND id_usuario = :usuario
                """).param("id", id).param("usuario", usuario)
                .query((fila, numero) -> new DatosPedido(resumen(fila, numero),
                        fila.getLong("id_direccion"), fila.getLong("id_metodo_pago"))).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var articulos = jdbc.sql("""
                SELECT d.id_prenda, p.nombre, d.talla, d.cantidad, d.precio_unitario
                FROM pedido_detalle d JOIN prenda p ON p.id_prenda = d.id_prenda
                WHERE d.id_pedido = :id ORDER BY d.id_detalle
                """).param("id", id).query((fila, numero) -> new Articulo(fila.getLong("id_prenda"),
                fila.getString("nombre"), fila.getString("talla"), fila.getInt("cantidad"),
                fila.getBigDecimal("precio_unitario"))).list();
        return new Orden(datos.resumen(), articulos, datos.direccion(), datos.metodo());
    }

    private static Resumen resumen(ResultSet fila, int numero) throws SQLException {
        return new Resumen(fila.getLong("id_pedido"), fila.getObject("fecha", LocalDateTime.class),
                fila.getString("estado"), fila.getBigDecimal("total"));
    }

    public Opciones opciones(Long usuario) {
        return new Opciones(direcciones.findByUsuarioIdUsuarioOrderByIdDireccionAsc(usuario).stream()
                .map(direccion -> new Opcion(direccion.getIdDireccion(), direccion.getProvincia() + ", "
                        + direccion.getCanton() + ", " + direccion.getDireccionExacta())).toList(),
                metodos.findByUsuarioIdUsuarioOrderByIdMetodoPagoAsc(usuario).stream()
                        .map(metodo -> new Opcion(metodo.getIdMetodoPago(), metodo.getTipo().name(),
                                metodo.getTipo() == Tipo.TARJETA
                                        ? metodo.getUltimosCuatro() : null)).toList());
    }

    @Transactional
    public Long confirmar(Long usuario, Long direccion, Long metodo, String codigoCupon) {
        usuarios.bloquearPorId(usuario).orElseThrow(() -> new CarritoException("carrito.usuario.inexistente"));
        validarDatos(usuario, direccion, metodo);

        var carrito = lineas.findByIdUsuarioOrderByIdPrendaAscTallaAsc(usuario);
        if (carrito.isEmpty()) {
            throw new CarritoException("pedido.carritoVacio");
        }
        Cupon cupon = codigoCupon == null ? null : cupones.buscarAplicable(codigoCupon, usuario)
                .orElseThrow(() -> new CarritoException("carrito.cupon.invalido"));

        // Orden común de bloqueo para dos pedidos que incluyan las mismas prendas.
        var detalles = carrito.stream().map(linea -> {
            var prenda = prendas.bloquearPorId(linea.getIdPrenda())
                    .orElseThrow(() -> new CarritoException("carrito.variante.inexistente"));
            var variante = inventario.bloquearVariante(linea.getIdPrenda(), linea.getTalla())
                    .orElseThrow(() -> new CarritoException("carrito.variante.inexistente"));
            if (variante.getCantidad() < linea.getCantidad()) {
                throw new CarritoException("carrito.stock.insuficiente");
            }
            return new Detalle(variante, linea.getCantidad(), prenda.getPrecio());
        }).toList();

        var subtotal = detalles.stream().map(detalle -> detalle.precio().multiply(BigDecimal.valueOf(detalle.cantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var total = subtotal.subtract(cupones.calcularDescuento(cupon, subtotal));
        var clave = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO pedido (id_usuario, id_direccion, id_metodo_pago, total)
                VALUES (:usuario, :direccion, :metodo, :total)
                """).param("usuario", usuario).param("direccion", direccion).param("metodo", metodo)
                .param("total", total).update(clave, "id_pedido");
        Long pedido = clave.getKey().longValue();
        for (Detalle detalle : detalles) {
            var variante = detalle.variante();
            variante.actualizarCantidad(variante.getCantidad() - detalle.cantidad());
            jdbc.sql("""
                    INSERT INTO pedido_detalle (id_pedido, id_prenda, talla, cantidad, precio_unitario)
                    VALUES (:pedido, :prenda, :talla, :cantidad, :precio)
                    """).param("pedido", pedido).param("prenda", variante.getPrenda().getIdPrenda())
                    .param("talla", variante.getTalla()).param("cantidad", detalle.cantidad())
                    .param("precio", detalle.precio()).update();
        }
        lineas.deleteAll(carrito);
        registrarEstado(pedido, Estado.PENDIENTE);
        return pedido;
    }

    @Transactional
    public void editar(Long usuario, Long id, Long direccion, Long metodo) {
        Pedido pedido = bloquearPendiente(usuario, id);
        validarDatos(usuario, direccion, metodo);
        pedido.setIdDireccion(direccion);
        pedido.setIdMetodoPago(metodo);
    }

    @Transactional
    public void cancelar(Long usuario, Long id) {
        Pedido pedido = bloquearPendiente(usuario, id);
        devolverInventario(id);
        pedido.setEstado(Estado.CANCELADO);
        registrarEstado(id, Estado.CANCELADO);
    }

    void devolverInventario(Long id) {
        // El pedido conserva su detalle y la variante se recupera si fue retirada del inventario.
        jdbc.sql("""
                INSERT INTO inventario (id_prenda, talla, cantidad)
                SELECT detalle.id_prenda, detalle.talla, detalle.cantidad
                FROM pedido_detalle detalle
                WHERE detalle.id_pedido = :id
                ORDER BY detalle.id_prenda, detalle.talla
                ON DUPLICATE KEY UPDATE cantidad = inventario.cantidad + detalle.cantidad
                """).param("id", id).update();
    }

    private Pedido bloquearPendiente(Long usuario, Long id) {
        Pedido pedido = pedidos.bloquearPedidoDelCliente(id, usuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (pedido.getEstado() != Estado.PENDIENTE) {
            throw new CarritoException("pedido.soloPendiente");
        }
        return pedido;
    }

    private void validarDatos(Long usuario, Long direccion, Long metodo) {
        if (direcciones.findByIdDireccionAndUsuarioIdUsuario(direccion, usuario).isEmpty()
                || metodos.findByIdMetodoPagoAndUsuarioIdUsuario(metodo, usuario).isEmpty()) {
            throw new CarritoException("pedido.datosInvalidos");
        }
    }

    private void registrarEstado(Long id, Estado estado) {
        jdbc.sql("""
                INSERT INTO seguimiento_pedido (id_pedido, estado)
                VALUES (:pedido, :estado)
                """).param("pedido", id).param("estado", estado.name()).update();
    }

    public record Resumen(Long id, LocalDateTime fecha, String estado, BigDecimal total) {
    }

    private record DatosPedido(Resumen resumen, Long direccion, Long metodo) {
    }

    public record Orden(Resumen resumen, List<Articulo> articulos, Long direccion, Long metodo) {
    }

    public record Articulo(Long idPrenda, String nombre, String talla, int cantidad, BigDecimal precioUnitario) {
    }

    private record Detalle(Inventario variante, int cantidad, BigDecimal precio) {
    }

    public record Opciones(List<Opcion> direcciones, List<Opcion> metodos) {
    }

    public record Opcion(Long id, String etiqueta, String referencia) {
        public Opcion(Long id, String etiqueta) {
            this(id, etiqueta, null);
        }
    }
}
