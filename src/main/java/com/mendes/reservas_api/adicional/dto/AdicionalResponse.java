package com.mendes.reservas_api.adicional.dto;

import com.mendes.reservas_api.adicional.Adicional;

import java.math.BigDecimal;

public record AdicionalResponse(
        Long id,
        String nome,
        String descricao,
        BigDecimal preco,
        boolean ativo
) {

    public static AdicionalResponse de(Adicional adicional) {
        return new AdicionalResponse(
                adicional.getId(),
                adicional.getNome(),
                adicional.getDescricao(),
                adicional.getPreco(),
                adicional.isAtivo()
        );
    }
}
