package com.mendes.reservas_api.scheduler;

import com.mendes.reservas_api.pagamento.Pagamento;
import com.mendes.reservas_api.pagamento.PagamentoRepository;
import com.mendes.reservas_api.pagamento.PagamentoStatus;
import com.mendes.reservas_api.reserva.Reserva;
import com.mendes.reservas_api.reserva.ReservaRepository;
import com.mendes.reservas_api.reserva.ReservaStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReservaExpiracaoScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReservaExpiracaoScheduler.class);

    private final ReservaRepository reservaRepository;
    private final PagamentoRepository pagamentoRepository;

    public ReservaExpiracaoScheduler(ReservaRepository reservaRepository, PagamentoRepository pagamentoRepository) {
        this.reservaRepository = reservaRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void expirarReservasVencidas() {
        List<Reserva> vencidas = reservaRepository.buscarAguardandoPagamentoVencidas(LocalDateTime.now());

        for (Reserva reserva : vencidas) {
            reserva.setStatus(ReservaStatus.EXPIRADA);
            reservaRepository.save(reserva);

            Pagamento pagamento = reserva.getPagamento();
            if (pagamento != null) {
                pagamento.setStatus(PagamentoStatus.EXPIRADO);
                pagamentoRepository.save(pagamento);
            }
        }

        if (!vencidas.isEmpty()) {
            log.info("{} reserva(s) expirada(s) por falta de pagamento", vencidas.size());
        }
    }
}
