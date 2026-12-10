package com.tienda.controller;

import com.tienda.SecurityConfig;
import com.tienda.domain.Cupon;
import com.tienda.domain.Inventario;
import com.tienda.domain.LineaCarrito;
import com.tienda.domain.Prenda;
import com.tienda.domain.Rol;
import com.tienda.domain.Usuario;
import com.tienda.dto.LineaCarritoVista;
import com.tienda.repository.CuponRepository;
import com.tienda.repository.InventarioRepository;
import com.tienda.repository.LineaCarritoRepository;
import com.tienda.repository.PrendaRepository;
import com.tienda.repository.UsuarioRepository;
import com.tienda.service.CarritoService;
import com.tienda.service.CarritoService.CarritoException;
import com.tienda.service.InventarioService;
import com.tienda.service.PedidoService;
import com.tienda.service.ResenaService;
import com.tienda.service.ResenaService.Resena;
import com.tienda.service.CuponService;
import com.tienda.service.UsuarioAutenticado;
import com.tienda.service.UsuarioDetailsService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({CarritoController.class, CatalogoController.class, InventarioController.class})
@Import({SecurityConfig.class, CarritoService.class, InventarioService.class, CuponService.class})
class CarritoControllerTest {
    @Autowired private MockMvc mvc;
    @Autowired private PasswordEncoder claves;
    @MockitoBean private InventarioRepository inventario;
    @MockitoBean private LineaCarritoRepository lineas;
    @MockitoBean private UsuarioRepository usuarios;
    @MockitoBean private UsuarioDetailsService detalles;
    @MockitoBean private CuponRepository cupones;
    @MockitoBean private PrendaRepository prendas;
    @MockitoBean private PedidoService pedidos;
    @MockitoBean private ResenaService resenas;
    private Prenda prenda;

    @BeforeEach
    void prepararInventario() {
        prenda = new Prenda();
        ReflectionTestUtils.setField(prenda, "idPrenda", 7L);
        ReflectionTestUtils.setField(prenda, "nombre", "Camiseta");
        ReflectionTestUtils.setField(prenda, "precio", new BigDecimal("7500.00"));
        var variante = new Inventario();
        ReflectionTestUtils.setField(variante, "idInventario", 5L);
        ReflectionTestUtils.setField(variante, "prenda", prenda);
        ReflectionTestUtils.setField(variante, "talla", "M");
        ReflectionTestUtils.setField(variante, "cantidad", 3);
        when(inventario.findAllByOrderByPrendaNombreAscTallaAsc()).thenReturn(List.of(variante));
        when(inventario.findByPrendaIdPrendaAndTalla(7L, "M")).thenReturn(Optional.of(variante));
        when(inventario.findByPrendaIdPrendaOrderByTallaAsc(7L)).thenReturn(List.of(variante));
        when(prendas.findAllByOrderByNombreAsc()).thenReturn(List.of(prenda));
        when(prendas.findById(7L)).thenReturn(Optional.of(prenda));
        when(resenas.listar(7L)).thenReturn(List.of());
        when(pedidos.opciones(anyLong())).thenReturn(new PedidoService.Opciones(List.of(), List.of()));
        when(inventario.findByIdInventario(5L)).thenReturn(Optional.of(variante));
        when(inventario.findByIdInventarioInOrderByIdInventarioAsc(anyCollection())).thenReturn(List.of(variante));
    }

    @Test
    void visitanteAgregaEditaYQuitaPrendasEnSuSesion() throws Exception {
        var sesion = new MockHttpSession();
        mvc.perform(get("/catalogo/listado").session(sesion)).andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/carrito/agregar/7\"")));
        agregar(sesion);
        mvc.perform(get("/carrito/listado").session(sesion)).andExpect(status().isOk())
                .andExpect(content().string(containsString("/carrito/compra")))
                .andExpect(model().attribute("total", new BigDecimal("7500.00")));
        mvc.perform(get("/carrito/listado")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Camiseta"))));
        mvc.perform(get("/carrito/modifica/-5")).andExpect(redirectedUrl("/carrito/listado"))
                .andExpect(flash().attributeExists("error"));
        mvc.perform(get("/carrito/modifica/-5").session(sesion)).andExpect(status().isOk());
        mvc.perform(post("/carrito/modifica/-5").session(sesion).with(csrf()).param("cantidad", "4"))
                .andExpect(redirectedUrl("/carrito/listado")).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/carrito/modifica/-5").session(sesion).with(csrf()).param("cantidad", "2"))
                .andExpect(redirectedUrl("/carrito/listado"));
        mvc.perform(get("/carrito/listado").session(sesion))
                .andExpect(model().attribute("total", new BigDecimal("15000.00")));
        mvc.perform(get("/carrito/eliminar/-5").session(sesion)).andExpect(status().isOk());
        mvc.perform(post("/carrito/eliminar/-5").session(sesion)).andExpect(status().isForbidden());
        mvc.perform(post("/carrito/eliminar/-5").session(sesion).with(csrf()))
                .andExpect(redirectedUrl("/carrito/listado"));
        mvc.perform(get("/carrito/listado").session(sesion))
                .andExpect(content().string(not(containsString("Camiseta"))));
        verifyNoInteractions(lineas, usuarios);
    }

    @Test
    void compraPideLoginYCombinaLosCarritosUnaSolaVezSegunExistencias() throws Exception {
        var sesion = new MockHttpSession();
        agregar(sesion);
        agregar(sesion);
        var usuario = new Usuario();
        usuario.setIdUsuario(9L);
        usuario.setCorreo("cliente@example.com");
        usuario.setContrasena(claves.encode("contrasena-prueba"));
        usuario.setRol(Rol.CLIENTE);
        when(detalles.loadUserByUsername(usuario.getCorreo())).thenReturn(new UsuarioAutenticado(usuario));
        when(usuarios.bloquearPorId(9L)).thenReturn(Optional.of(usuario));
        var existente = new LineaCarrito(9L, 7L, "M");
        existente.cambiarCantidad(2);
        when(lineas.findByIdUsuarioAndIdPrendaAndTalla(9L, 7L, "M")).thenReturn(Optional.of(existente));

        mvc.perform(get("/carrito/compra").session(sesion)).andExpect(redirectedUrl("/login"));
        mvc.perform(post("/login").session(sesion).with(csrf())
                .param("correo", usuario.getCorreo()).param("contrasena", "contrasena-prueba"))
                .andExpect(header().string("Location", endsWith("/carrito/compra")));
        mvc.perform(get("/carrito/compra").session(sesion)).andExpect(status().isOk())
                .andExpect(model().attribute("revisandoCompra", true)).andExpect(model().attributeExists("error"));
        mvc.perform(get("/carrito/compra").session(sesion)).andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("error"));
        verify(lineas).save(argThat(linea -> linea == existente && linea.getCantidad() == 3));
        verify(usuarios).bloquearPorId(9L);
    }

    @Test
    void cuponPrivadoSoloDescuentaEnElCarritoDelTitular() throws Exception {
        var cupon = new Cupon();
        cupon.actualizar("CLIENTE25", new BigDecimal("25.00"), java.time.LocalDate.now().plusDays(30), true);
        ReflectionTestUtils.setField(cupon, "idUsuario", 9L);
        var linea = new LineaCarritoVista(1L, 7L, "Camiseta", "", null, "M",
                new BigDecimal("7500.00"), 1, 3);
        when(lineas.listarPorUsuario(9L)).thenReturn(List.of(linea));
        when(lineas.listarPorUsuario(10L)).thenReturn(List.of(linea));
        when(cupones.findByCodigoAndActivoTrueAndFechaVencimientoGreaterThanEqual(eq("CLIENTE25"), any()))
                .thenReturn(Optional.of(cupon));
        when(cupones.findByIdUsuarioAndActivoTrueAndFechaVencimientoGreaterThanEqualOrderByCodigoAsc(eq(9L), any()))
                .thenReturn(List.of(cupon));
        var sesion = new MockHttpSession();
        var titular = user(cliente(9L));
        var otro = user(cliente(10L));

        mvc.perform(get("/carrito/cupon")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/carrito/listado").with(otro))
                .andExpect(content().string(not(containsString("CLIENTE25"))));
        mvc.perform(post("/carrito/cupon/aplicar").with(otro).with(csrf()).param("codigo", "CLIENTE25"))
                .andExpect(redirectedUrl("/carrito/listado")).andExpect(flash().attributeExists("error"));
        mvc.perform(get("/carrito/listado").session(sesion).with(titular))
                .andExpect(content().string(containsString("CLIENTE25")));
        mvc.perform(post("/carrito/cupon/aplicar").session(sesion).with(titular).with(csrf())
                .param("codigo", " cliente25 "))
                .andExpect(redirectedUrl("/carrito/listado")).andExpect(flash().attributeExists("todoOk"));
        mvc.perform(get("/carrito/compra").session(sesion).with(titular))
                .andExpect(model().attribute("descuento", new BigDecimal("1875.00")))
                .andExpect(model().attribute("total", new BigDecimal("5625.00")));
        mvc.perform(post("/carrito/cupon/quitar").session(sesion).with(titular).with(csrf()))
                .andExpect(redirectedUrl("/carrito/listado"));
        mvc.perform(get("/carrito/listado").session(sesion).with(titular))
                .andExpect(model().attribute("total", new BigDecimal("7500.00")));
    }

    @Test
    void agrupaTallasYAgregaCantidadDesdeCatalogoYFicha() throws Exception {
        var variante = new Inventario(prenda, "L");
        var existente = inventario.findByPrendaIdPrendaAndTalla(7L, "M").orElseThrow();
        when(inventario.findAllByOrderByPrendaNombreAscTallaAsc()).thenReturn(List.of(existente, variante));
        when(inventario.findByPrendaIdPrendaOrderByTallaAsc(7L)).thenReturn(List.of(existente, variante));
        when(inventario.findByPrendaIdPrendaAndTalla(7L, "L")).thenReturn(Optional.of(variante));
        var sesion = new MockHttpSession();
        mvc.perform(get("/catalogo/listado"))
                .andExpect(resultado -> org.junit.jupiter.api.Assertions.assertEquals(1,
                        resultado.getResponse().getContentAsString().split("<article ", -1).length - 1))
                .andExpect(content().string(containsString("data-bs-target=\"#compra-7\"")))
                .andExpect(content().string(containsString("value=\"L\"")));
        mvc.perform(get("/catalogo/prenda/7")).andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"M\"")))
                .andExpect(content().string(containsString("max=\"3\"")))
                .andExpect(content().string(containsString("Unidades disponibles: 3")));
        mvc.perform(post("/carrito/agregar/7").session(sesion).with(csrf())
                .param("origen", "catalogo").param("talla", "M").param("cantidad", "2"))
                .andExpect(redirectedUrl("/catalogo/listado")).andExpect(flash().attributeExists("todoOk"));
        mvc.perform(post("/carrito/agregar/7").session(sesion).with(csrf())
                .param("origen", "ficha").param("talla", "L").param("cantidad", "1"))
                .andExpect(redirectedUrl("/catalogo/prenda/7")).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/carrito/agregar/7").session(sesion).with(csrf())
                .param("origen", "ficha").param("talla", "30"))
                .andExpect(flash().attributeExists("error"));
        mvc.perform(get("/carrito/listado").session(sesion))
                .andExpect(model().attribute("total", new BigDecimal("15000.00")));
    }

    @Test
    void inventarioSoloParaAdministradorYConTallasAlfabeticas() throws Exception {
        var admin = user(persona(11L, Rol.ADMIN));
        mvc.perform(get("/admin/inventario").with(user(cliente(9L)))).andExpect(status().isForbidden());
        mvc.perform(get("/admin/inventario").with(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"XS\"")))
                .andExpect(content().string(containsString("value=\"XL\"")))
                .andExpect(content().string(containsString(">3</td>")))
                .andExpect(content().string(not(containsString("value=\"28\""))));
        mvc.perform(post("/admin/inventario/7/guardar").with(admin).with(csrf())
                .param("talla", "28").param("cantidad", "2")).andExpect(flash().attributeExists("error"));
        when(prendas.bloquearPorId(7L)).thenReturn(Optional.of(prenda));
        mvc.perform(post("/admin/inventario/7/guardar").with(admin).with(csrf())
                .param("talla", "XS").param("cantidad", "2")).andExpect(flash().attributeExists("todoOk"));
        verify(inventario).save(argThat(variante -> variante.getTalla().equals("XS") && variante.getCantidad() == 2));
    }

    @Test
    void resenasMuestranAccionesPorRolYModeracionRequiereCsrf() throws Exception {
        var comentario = new Resena(17L, 9L, 4, "Me gustó", LocalDateTime.of(2026, 12, 9, 12, 0));
        var otro = user(cliente(10L));
        var autor = user(cliente(9L));
        var admin = user(persona(11L, Rol.ADMIN));
        when(resenas.listar(7L)).thenReturn(List.of(comentario));
        mvc.perform(get("/catalogo/prenda/7").with(otro))
                .andExpect(content().string(not(containsString("action=\"/resena/"))));
        mvc.perform(get("/catalogo/prenda/7").with(autor))
                .andExpect(content().string(containsString("action=\"/resena/7/17/modificar\"")))
                .andExpect(content().string(containsString("action=\"/resena/7/17/eliminar\"")));
        mvc.perform(get("/catalogo/prenda/7").with(admin))
                .andExpect(content().string(not(containsString("action=\"/resena/7/17/modificar\""))))
                .andExpect(content().string(containsString("action=\"/resena/7/17/eliminar\"")));
        mvc.perform(post("/resena/7/17/eliminar").with(admin)).andExpect(status().isForbidden());
        mvc.perform(post("/resena/7/17/modificar").with(admin).with(csrf())
                .param("calificacion", "5").param("comentario", "Cambio")).andExpect(status().isForbidden());
        mvc.perform(post("/resena/7/17/eliminar").with(admin).with(csrf()))
                .andExpect(redirectedUrl("/catalogo/prenda/7#resenas"));
        verify(resenas).eliminar(11L, 7L, 17L, true);
    }

    @Test
    void confirmarCompraUsaElClienteAutenticadoYConservaLaRevisionSiNoHayStock() throws Exception {
        var cliente = user(cliente(9L));
        when(pedidos.confirmar(9L, 1L, 2L, null))
                .thenThrow(new CarritoException("carrito.stock.insuficiente")).thenReturn(33L);
        mvc.perform(post("/carrito/compra/confirmar").with(cliente).with(csrf())
                .param("direccion", "1").param("metodo", "2"))
                .andExpect(redirectedUrl("/carrito/compra")).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/carrito/compra/confirmar").with(cliente).with(csrf())
                .param("direccion", "1").param("metodo", "2"))
                .andExpect(redirectedUrl("/perfil/ordenes/33")).andExpect(flash().attributeExists("todoOk"));
    }

    private UsuarioAutenticado cliente(long id) {
        return persona(id, Rol.CLIENTE);
    }

    private UsuarioAutenticado persona(long id, Rol rol) {
        var usuario = new Usuario();
        usuario.setIdUsuario(id);
        usuario.setCorreo("cliente" + id + "@example.com");
        usuario.setContrasena("prueba");
        usuario.setRol(rol);
        return new UsuarioAutenticado(usuario);
    }

    private void agregar(MockHttpSession sesion) throws Exception {
        mvc.perform(post("/carrito/agregar/7").session(sesion).with(csrf()).param("talla", "M"))
                .andExpect(redirectedUrl("/carrito/listado")).andExpect(flash().attributeExists("todoOk"));
    }
}
