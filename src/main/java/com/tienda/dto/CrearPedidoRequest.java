package com.tienda.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record CrearPedidoRequest(

    @NotNull
    @Positive
    Long idUsuario,

    @NotNull
    @Positive
    Long idDireccion,

    @NotNull
    @Positive
    Long idMetodoPago,

    @NotNull
    @DecimalMin("0.01")
    BigDecimal total

) {}
