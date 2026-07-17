package com.mendes.reservas_api.pagamento.gateway;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

public class MercadoPagoDtos {

    private MercadoPagoDtos() {
    }

    public record ItemRequest(
            String title,
            Integer quantity,
            @JsonProperty("unit_price") BigDecimal unitPrice,
            @JsonProperty("currency_id") String currencyId
    ) {
    }

    public record BackUrls(
            String success,
            String pending,
            String failure
    ) {
    }

    public record PreferenceRequest(
            List<ItemRequest> items,
            @JsonProperty("external_reference") String externalReference,
            @JsonProperty("notification_url") String notificationUrl,
            @JsonProperty("back_urls") BackUrls backUrls,
            @JsonProperty("auto_return") String autoReturn
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PreferenceResponse(
            String id,
            @JsonProperty("init_point") String initPoint
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PaymentResponse(
            String status,
            @JsonProperty("external_reference") String externalReference,
            @JsonProperty("payment_type_id") String paymentTypeId
    ) {
    }
}
