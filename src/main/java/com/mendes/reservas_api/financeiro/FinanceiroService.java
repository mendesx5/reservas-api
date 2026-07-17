package com.mendes.reservas_api.financeiro;

import com.mendes.reservas_api.common.exception.BusinessException;
import com.mendes.reservas_api.financeiro.dto.FaturamentoItem;
import com.mendes.reservas_api.financeiro.dto.ResumoFinanceiroResponse;
import com.mendes.reservas_api.pagamento.PagamentoRepository;
import com.mendes.reservas_api.reserva.ReservaAdicionalRepository;
import com.mendes.reservas_api.reserva.ReservaRepository;
import com.mendes.reservas_api.reserva.ReservaStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FinanceiroService {

    private final ReservaRepository reservaRepository;
    private final ReservaAdicionalRepository reservaAdicionalRepository;
    private final PagamentoRepository pagamentoRepository;

    public FinanceiroService(
            ReservaRepository reservaRepository,
            ReservaAdicionalRepository reservaAdicionalRepository,
            PagamentoRepository pagamentoRepository
    ) {
        this.reservaRepository = reservaRepository;
        this.reservaAdicionalRepository = reservaAdicionalRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Transactional(readOnly = true)
    public ResumoFinanceiroResponse gerarResumo(String periodo) {
        LocalDateTime inicio = calcularInicioPeriodo(periodo);
        LocalDateTime fim = LocalDateTime.now();

        BigDecimal totalRecebido = reservaRepository.somarValorPorStatusEPeriodo(ReservaStatus.CONFIRMADA, inicio, fim)
                .add(reservaRepository.somarValorPorStatusEPeriodo(ReservaStatus.CONCLUIDA, inicio, fim));
        BigDecimal totalPendente = reservaRepository.somarValorPorStatusEPeriodo(ReservaStatus.AGUARDANDO_PAGAMENTO, inicio, fim);
        long qtdConfirmadas = reservaRepository.contarPorStatusEPeriodo(ReservaStatus.CONFIRMADA, inicio, fim);
        long qtdExpiradas = reservaRepository.contarPorStatusEPeriodo(ReservaStatus.EXPIRADA, inicio, fim);

        List<FaturamentoItem> faturamentoPorAdicional = reservaAdicionalRepository
                .somarFaturamentoPorAdicional(inicio, fim)
                .stream()
                .map(linha -> new FaturamentoItem((String) linha[0], (BigDecimal) linha[1]))
                .toList();

        List<FaturamentoItem> faturamentoPorMetodo = pagamentoRepository
                .somarFaturamentoPorMetodo(inicio, fim)
                .stream()
                .map(linha -> new FaturamentoItem(String.valueOf(linha[0]), (BigDecimal) linha[1]))
                .toList();

        return new ResumoFinanceiroResponse(
                totalRecebido,
                totalPendente,
                qtdConfirmadas,
                qtdExpiradas,
                faturamentoPorAdicional,
                faturamentoPorMetodo
        );
    }

    private LocalDateTime calcularInicioPeriodo(String periodo) {
        LocalDate hoje = LocalDate.now();
        return switch (periodo == null ? "mensal" : periodo) {
            case "diario" -> hoje.atStartOfDay();
            case "semanal" -> hoje.minusDays(7).atStartOfDay();
            case "mensal" -> hoje.withDayOfMonth(1).atStartOfDay();
            default -> throw new BusinessException("periodo deve ser diario, semanal ou mensal");
        };
    }
}
