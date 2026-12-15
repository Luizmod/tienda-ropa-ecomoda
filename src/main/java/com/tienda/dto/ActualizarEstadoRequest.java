package com.tienda.dto;

import com.tienda.domain.Pedido;
import jakarta.validation.constraints.NotNull;

public record ActualizarEstadoRequest(

    @NotNull
    Pedido.Estado estado

) {}
