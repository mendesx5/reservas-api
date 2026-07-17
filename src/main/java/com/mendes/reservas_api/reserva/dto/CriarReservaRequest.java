package com.mendes.reservas_api.reserva.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record CriarReservaRequest(

        @NotNull(message = "localId e obrigatorio")
        Long localId,

        @NotNull(message = "dataInicio e obrigatoria")
        @Future(message = "dataInicio deve ser no futuro")
        LocalDateTime dataInicio,

        @NotNull(message = "dataFim e obrigatoria")
        @Future(message = "dataFim deve ser no futuro")
        LocalDateTime dataFim,

        @NotBlank(message = "nomeCliente e obrigatorio")
        String nomeCliente,

        @NotBlank(message = "telefoneCliente e obrigatorio")
        String telefoneCliente,

        @Email(message = "emailCliente deve ser um email valido")
        String emailCliente,

        @Valid
        List<AdicionalSelecionadoRequest> adicionais
) {
}
