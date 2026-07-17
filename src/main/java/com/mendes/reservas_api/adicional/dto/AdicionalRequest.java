package com.mendes.reservas_api.adicional.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AdicionalRequest(

        @NotBlank(message = "nome e obrigatorio")
        String nome,

        String descricao,

        @NotNull(message = "preco e obrigatorio")
        @DecimalMin(value = "0.0", inclusive = false, message = "preco deve ser maior que zero")
        BigDecimal preco
) {
}
