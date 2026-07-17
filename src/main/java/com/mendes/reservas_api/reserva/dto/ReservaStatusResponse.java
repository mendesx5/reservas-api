package com.mendes.reservas_api.reserva.dto;

import com.mendes.reservas_api.reserva.Reserva;
import com.mendes.reservas_api.reserva.ReservaAdicional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ReservaStatusResponse(
        UUID codigoAcesso,
        String status,
        String nomeLocal,
        LocalDateTime dataInicio,
        LocalDateTime dataFim,
        BigDecimal valorTotal,
        String checkoutUrl,
        List<AdicionalItemResponse> adicionais
) {

    public static ReservaStatusResponse de(Reserva reserva, List<ReservaAdicional> adicionais) {
        String checkoutUrl = reserva.getPagamento() != null ? reserva.getPagamento().getCheckoutUrl() : null;
        return new ReservaStatusResponse(
                reserva.getCodigoAcesso(),
                reserva.getStatus().name(),
                reserva.getLocal().getNome(),
                reserva.getDataInicio(),
                reserva.getDataFim(),
                reserva.getValorTotal(),
                checkoutUrl,
                adicionais.stream().map(AdicionalItemResponse::de).toList()
        );
    }
}
