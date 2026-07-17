package com.mendes.reservas_api.financeiro.dto;

import java.math.BigDecimal;
import java.util.List;

public record ResumoFinanceiroResponse(
        BigDecimal totalRecebido,
        BigDecimal totalPendente,
        long qtdConfirmadas,
        long qtdExpiradas,
        List<FaturamentoItem> faturamentoPorAdicional,
        List<FaturamentoItem> faturamentoPorMetodoPagamento
) {
}
