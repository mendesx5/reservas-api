package com.mendes.reservas_api.pagamento.gateway;

import com.mendes.reservas_api.reserva.Reserva;

public interface GatewayPagamentoService {

    CobrancaCriada criarCobranca(Reserva reserva);

    StatusPagamentoConsultado consultarPagamento(String paymentId);
}
