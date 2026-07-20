package com.mendes.reservas_api.pagamento.webhook;

import com.mendes.reservas_api.pagamento.gateway.GatewayPagamentoService;
import com.mendes.reservas_api.pagamento.gateway.MercadoPagoProperties;
import com.mendes.reservas_api.pagamento.gateway.StatusPagamentoConsultado;
import com.mendes.reservas_api.reserva.ReservaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
public class WebhookController {

    private final WebhookSignatureValidator signatureValidator;
    private final GatewayPagamentoService gatewayPagamentoService;
    private final ReservaService reservaService;
    private final MercadoPagoProperties properties;

    @PostMapping("/api/webhooks/pagamento")
    public ResponseEntity<Void> receberNotificacao(
            @RequestParam(name = "data.id", required = false) String dataId,
            @RequestParam(name = "type", required = false) String tipo,
            @RequestHeader(name = "x-signature", required = false) String assinatura,
            @RequestHeader(name = "x-request-id", required = false) String requestId
    ) {
        if (dataId == null || !"payment".equalsIgnoreCase(tipo)) {
            return ResponseEntity.ok().build();
        }

        boolean assinaturaValida = signatureValidator.validar(dataId, requestId, assinatura, properties.webhookSecret());
        if (!assinaturaValida) {
            log.warn("Assinatura invalida recebida no webhook de pagamento para data.id={}", dataId);
            return ResponseEntity.status(401).build();
        }

        StatusPagamentoConsultado status = gatewayPagamentoService.consultarPagamento(dataId);
        reservaService.confirmarPagamento(status);

        return ResponseEntity.ok().build();
    }
}
