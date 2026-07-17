package com.mendes.reservas_api.pagamento.webhook;

import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;

@Component
public class WebhookSignatureValidator {

    private static final String ALGORITMO = "HmacSHA256";

    public boolean validar(String dataId, String requestId, String cabecalhoAssinatura, String segredo) {
        if (cabecalhoAssinatura == null || cabecalhoAssinatura.isBlank() || dataId == null) {
            return false;
        }

        Map<String, String> partes = extrairPartes(cabecalhoAssinatura);
        String ts = partes.get("ts");
        String assinaturaRecebida = partes.get("v1");

        if (ts == null || assinaturaRecebida == null) {
            return false;
        }

        String manifest = "id:" + dataId + ";request-id:" + requestId + ";ts:" + ts + ";";
        String assinaturaCalculada = calcularHmac(manifest, segredo);

        return MessageDigest.isEqual(
                assinaturaCalculada.getBytes(StandardCharsets.UTF_8),
                assinaturaRecebida.getBytes(StandardCharsets.UTF_8)
        );
    }

    private Map<String, String> extrairPartes(String cabecalho) {
        Map<String, String> partes = new HashMap<>();
        for (String parte : cabecalho.split(",")) {
            String[] chaveValor = parte.split("=", 2);
            if (chaveValor.length == 2) {
                partes.put(chaveValor[0].trim(), chaveValor[1].trim());
            }
        }
        return partes;
    }

    private String calcularHmac(String manifest, String segredo) {
        try {
            Mac mac = Mac.getInstance(ALGORITMO);
            mac.init(new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), ALGORITMO));
            byte[] resultado = mac.doFinal(manifest.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : resultado) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao calcular assinatura do webhook", ex);
        }
    }
}
