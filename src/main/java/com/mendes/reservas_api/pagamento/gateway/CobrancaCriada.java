package com.mendes.reservas_api.pagamento.gateway;

public record CobrancaCriada(
        String preferenceId,
        String checkoutUrl
) {
}
