package com.mendes.reservas_api.reserva.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReservaCriadaResponse(
        UUID codigoAcesso,
        String checkoutUrl,
        BigDecimal valorTotal,
        LocalDateTime expiraEm
) {
}
