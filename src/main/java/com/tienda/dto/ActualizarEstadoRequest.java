package com.tienda.dto;

import com.tienda.domain.Pedido;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActualizarEstadoRequest(

    @NotNull
    Pedido.Estado estado,

    @Size(max = 500)
    String detalle

) {}
