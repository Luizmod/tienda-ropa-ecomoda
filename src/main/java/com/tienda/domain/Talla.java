package com.tienda.domain;

import java.util.List;
import java.util.Locale;

public final class Talla {
    public static final List<String> OPCIONES = List.of("XS", "S", "M", "L", "XL");

    private Talla() {
    }

    public static String normalizar(String talla) {
        return talla == null ? "" : talla.strip().toUpperCase(Locale.ROOT);
    }

    public static boolean valida(String talla) {
        return OPCIONES.contains(normalizar(talla));
    }
}
