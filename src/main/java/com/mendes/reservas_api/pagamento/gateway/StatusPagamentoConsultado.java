package com.mendes.reservas_api.pagamento.gateway;

import com.mendes.reservas_api.pagamento.MetodoPagamento;

public record StatusPagamentoConsultado(
        String externalReference,
        boolean aprovado,
        MetodoPagamento metodo
) {
}
