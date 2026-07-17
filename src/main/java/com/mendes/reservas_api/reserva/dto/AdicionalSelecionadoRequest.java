package com.mendes.reservas_api.reserva.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AdicionalSelecionadoRequest(

        @NotNull(message = "adicionalId e obrigatorio")
        Long adicionalId,

        @NotNull(message = "quantidade e obrigatoria")
        @Positive(message = "quantidade deve ser maior que zero")
        Integer quantidade
) {
}
