package com.mendes.reservas_api.local.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record LocalRequest(

        @NotBlank(message = "nome e obrigatorio")
        String nome,

        String descricao,

        @Positive(message = "capacidade deve ser maior que zero")
        Integer capacidadeMax,

        @NotNull(message = "precoBase e obrigatorio")
        @DecimalMin(value = "0.0", inclusive = false, message = "precoBase deve ser maior que zero")
        BigDecimal precoBase
) {
}
