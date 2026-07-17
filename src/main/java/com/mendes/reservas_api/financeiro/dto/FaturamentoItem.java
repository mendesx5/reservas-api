package com.mendes.reservas_api.financeiro.dto;

import java.math.BigDecimal;

public record FaturamentoItem(
        String chave,
        BigDecimal valor
) {
}
