package com.mendes.reservas_api.local.dto;

import com.mendes.reservas_api.local.Local;

import java.math.BigDecimal;

public record LocalResponse(
        Long id,
        String nome,
        String descricao,
        Integer capacidadeMax,
        BigDecimal precoBase,
        boolean ativo
) {

    public static LocalResponse de(Local local) {
        return new LocalResponse(
                local.getId(),
                local.getNome(),
                local.getDescricao(),
                local.getCapacidadeMax(),
                local.getPrecoBase(),
                local.isAtivo()
        );
    }
}
