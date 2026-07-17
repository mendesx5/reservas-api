package com.mendes.reservas_api.reserva.dto;

import com.mendes.reservas_api.reserva.ReservaAdicional;

import java.math.BigDecimal;

public record AdicionalItemResponse(
        String nome,
        BigDecimal precoCobrado,
        Integer quantidade
) {

    public static AdicionalItemResponse de(ReservaAdicional reservaAdicional) {
        return new AdicionalItemResponse(
                reservaAdicional.getAdicional().getNome(),
                reservaAdicional.getPrecoCobrado(),
                reservaAdicional.getQuantidade()
        );
    }
}
