package com.mendes.reservas_api.pagamento.gateway;

import com.mendes.reservas_api.common.exception.BusinessException;
import com.mendes.reservas_api.pagamento.MetodoPagamento;
import com.mendes.reservas_api.reserva.Reserva;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Service
public class MercadoPagoService implements GatewayPagamentoService {

    private final RestClient restClient;
    private final MercadoPagoProperties properties;

    public MercadoPagoService(MercadoPagoProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getAccessToken())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public CobrancaCriada criarCobranca(Reserva reserva) {
        String referencia = reserva.getId().toString();
        String urlRetorno = properties.getSuccessUrl() + "/" + reserva.getCodigoAcesso();

        MercadoPagoDtos.PreferenceRequest requisicao = new MercadoPagoDtos.PreferenceRequest(
                List.of(new MercadoPagoDtos.ItemRequest(
                        "Reserva de espaco",
                        1,
                        reserva.getValorTotal(),
                        "BRL"
                )),
                referencia,
                properties.getNotificationUrl(),
                new MercadoPagoDtos.BackUrls(urlRetorno, urlRetorno, urlRetorno),
                "approved"
        );

        try {
            MercadoPagoDtos.PreferenceResponse resposta = restClient.post()
                    .uri("/checkout/preferences")
                    .body(requisicao)
                    .retrieve()
                    .body(MercadoPagoDtos.PreferenceResponse.class);

            if (resposta == null || resposta.initPoint() == null) {
                throw new BusinessException("Nao foi possivel gerar o link de pagamento");
            }

            return new CobrancaCriada(resposta.id(), resposta.initPoint());
        } catch (RestClientException ex) {
            throw new BusinessException("Falha ao se comunicar com o gateway de pagamento");
        }
    }

    @Override
    public StatusPagamentoConsultado consultarPagamento(String paymentId) {
        try {
            MercadoPagoDtos.PaymentResponse resposta = restClient.get()
                    .uri("/v1/payments/{id}", paymentId)
                    .retrieve()
                    .body(MercadoPagoDtos.PaymentResponse.class);

            if (resposta == null) {
                throw new BusinessException("Pagamento nao encontrado no gateway");
            }

            boolean aprovado = "approved".equalsIgnoreCase(resposta.status());
            MetodoPagamento metodo = "pix".equalsIgnoreCase(resposta.paymentTypeId())
                    ? MetodoPagamento.PIX
                    : MetodoPagamento.CARTAO;

            return new StatusPagamentoConsultado(resposta.externalReference(), aprovado, metodo);
        } catch (RestClientException ex) {
            throw new BusinessException("Falha ao consultar o pagamento no gateway");
        }
    }
}
