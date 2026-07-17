package com.mendes.reservas_api.reserva.dto;

import com.mendes.reservas_api.reserva.Reserva;
import com.mendes.reservas_api.reserva.ReservaAdicional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ReservaAdminResponse(
        Long id,
        UUID codigoAcesso,
        String status,
        String nomeLocal,
        LocalDateTime dataInicio,
        LocalDateTime dataFim,
        BigDecimal valorTotal,
        String nomeCliente,
        String telefoneCliente,
        String emailCliente,
        String statusPagamento,
        String metodoPagamento,
        List<AdicionalItemResponse> adicionais
) {

    public static ReservaAdminResponse de(Reserva reserva, List<ReservaAdicional> adicionais) {
        var pagamento = reserva.getPagamento();
        return new ReservaAdminResponse(
                reserva.getId(),
                reserva.getCodigoAcesso(),
                reserva.getStatus().name(),
                reserva.getLocal().getNome(),
                reserva.getDataInicio(),
                reserva.getDataFim(),
                reserva.getValorTotal(),
                reserva.getCliente().getNome(),
                reserva.getCliente().getTelefone(),
                reserva.getCliente().getEmail(),
                pagamento != null ? pagamento.getStatus().name() : null,
                pagamento != null && pagamento.getMetodo() != null ? pagamento.getMetodo().name() : null,
                adicionais.stream().map(AdicionalItemResponse::de).toList()
        );
    }
}
