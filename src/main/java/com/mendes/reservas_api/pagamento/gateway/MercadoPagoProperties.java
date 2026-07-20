package com.mendes.reservas_api.pagamento.gateway;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.mercadopago")
public record MercadoPagoProperties(
        String accessToken,
        String webhookSecret,
        String baseUrl,
        String notificationUrl,
        String successUrl
) {
}
