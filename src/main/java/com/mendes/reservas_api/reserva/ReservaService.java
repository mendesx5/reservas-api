package com.mendes.reservas_api.reserva;

import com.mendes.reservas_api.adicional.Adicional;
import com.mendes.reservas_api.adicional.AdicionalService;
import com.mendes.reservas_api.cliente.Cliente;
import com.mendes.reservas_api.cliente.ClienteRepository;
import com.mendes.reservas_api.common.exception.BusinessException;
import com.mendes.reservas_api.common.exception.HorarioIndisponivelException;
import com.mendes.reservas_api.common.exception.ResourceNotFoundException;
import com.mendes.reservas_api.local.Local;
import com.mendes.reservas_api.local.LocalService;
import com.mendes.reservas_api.pagamento.MetodoPagamento;
import com.mendes.reservas_api.pagamento.Pagamento;
import com.mendes.reservas_api.pagamento.PagamentoRepository;
import com.mendes.reservas_api.pagamento.PagamentoStatus;
import com.mendes.reservas_api.pagamento.gateway.CobrancaCriada;
import com.mendes.reservas_api.pagamento.gateway.GatewayPagamentoService;
import com.mendes.reservas_api.pagamento.gateway.StatusPagamentoConsultado;
import com.mendes.reservas_api.reserva.dto.CriarReservaRequest;
import com.mendes.reservas_api.reserva.dto.AdicionalSelecionadoRequest;
import com.mendes.reservas_api.reserva.dto.ReservaAdminResponse;
import com.mendes.reservas_api.reserva.dto.ReservaCriadaResponse;
import com.mendes.reservas_api.reserva.dto.ReservaStatusResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ReservaService {

    private static final Logger log = LoggerFactory.getLogger(ReservaService.class);

    private final ReservaRepository reservaRepository;
    private final ReservaAdicionalRepository reservaAdicionalRepository;
    private final PagamentoRepository pagamentoRepository;
    private final ClienteRepository clienteRepository;
    private final LocalService localService;
    private final AdicionalService adicionalService;
    private final GatewayPagamentoService gatewayPagamentoService;
    private final int minutosExpiracaoPagamento;

    public ReservaService(
            ReservaRepository reservaRepository,
            ReservaAdicionalRepository reservaAdicionalRepository,
            PagamentoRepository pagamentoRepository,
            ClienteRepository clienteRepository,
            LocalService localService,
            AdicionalService adicionalService,
            GatewayPagamentoService gatewayPagamentoService,
            @Value("${app.reserva.minutos-expiracao-pagamento}") int minutosExpiracaoPagamento
    ) {
        this.reservaRepository = reservaRepository;
        this.reservaAdicionalRepository = reservaAdicionalRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.clienteRepository = clienteRepository;
        this.localService = localService;
        this.adicionalService = adicionalService;
        this.gatewayPagamentoService = gatewayPagamentoService;
        this.minutosExpiracaoPagamento = minutosExpiracaoPagamento;
    }

    @Transactional
    public ReservaCriadaResponse criarReserva(CriarReservaRequest request) {
        if (!request.dataFim().isAfter(request.dataInicio())) {
            throw new BusinessException("dataFim deve ser posterior a dataInicio");
        }

        Local local = localService.buscarPorId(request.localId());
        if (!local.isAtivo()) {
            throw new BusinessException("Local indisponivel para reserva");
        }

        List<Reserva> conflitos = reservaRepository.buscarConflitos(local.getId(), request.dataInicio(), request.dataFim());
        if (!conflitos.isEmpty()) {
            throw new HorarioIndisponivelException("Ja existe uma reserva para este local no periodo informado");
        }

        Cliente cliente = clienteRepository.findFirstByTelefoneOrderByIdDesc(request.telefoneCliente())
                .orElseGet(Cliente::new);
        cliente.setNome(request.nomeCliente());
        cliente.setTelefone(request.telefoneCliente());
        cliente.setEmail(request.emailCliente());
        cliente = clienteRepository.save(cliente);

        List<AdicionalSelecionadoRequest> selecionados = request.adicionais() != null ? request.adicionais() : List.of();
        Map<Long, Adicional> adicionaisDisponiveis = adicionalService
                .buscarAtivosPorIds(selecionados.stream().map(AdicionalSelecionadoRequest::adicionalId).toList())
                .stream()
                .collect(Collectors.toMap(Adicional::getId, adicional -> adicional));

        for (AdicionalSelecionadoRequest selecionado : selecionados) {
            if (!adicionaisDisponiveis.containsKey(selecionado.adicionalId())) {
                throw new BusinessException("Adicional informado nao existe ou nao esta disponivel");
            }
        }

        BigDecimal valorTotal = local.getPrecoBase();
        for (AdicionalSelecionadoRequest selecionado : selecionados) {
            Adicional adicional = adicionaisDisponiveis.get(selecionado.adicionalId());
            valorTotal = valorTotal.add(adicional.getPreco().multiply(BigDecimal.valueOf(selecionado.quantidade())));
        }

        Reserva reserva = new Reserva();
        reserva.setCliente(cliente);
        reserva.setLocal(local);
        reserva.setDataInicio(request.dataInicio());
        reserva.setDataFim(request.dataFim());
        reserva.setValorTotal(valorTotal);
        reserva = reservaRepository.save(reserva);

        for (AdicionalSelecionadoRequest selecionado : selecionados) {
            Adicional adicional = adicionaisDisponiveis.get(selecionado.adicionalId());
            ReservaAdicional reservaAdicional = new ReservaAdicional();
            reservaAdicional.setReserva(reserva);
            reservaAdicional.setAdicional(adicional);
            reservaAdicional.setPrecoCobrado(adicional.getPreco());
            reservaAdicional.setQuantidade(selecionado.quantidade());
            reservaAdicionalRepository.save(reservaAdicional);
        }

        CobrancaCriada cobranca = gatewayPagamentoService.criarCobranca(reserva);

        Pagamento pagamento = new Pagamento();
        pagamento.setReserva(reserva);
        pagamento.setValor(valorTotal);
        pagamento.setGatewayPreferenceId(cobranca.preferenceId());
        pagamento.setCheckoutUrl(cobranca.checkoutUrl());
        pagamento.setExpiraEm(LocalDateTime.now().plusMinutes(minutosExpiracaoPagamento));
        pagamento = pagamentoRepository.save(pagamento);

        return new ReservaCriadaResponse(reserva.getCodigoAcesso(), cobranca.checkoutUrl(), valorTotal, pagamento.getExpiraEm());
    }

    @Transactional(readOnly = true)
    public ReservaStatusResponse buscarStatusPorCodigoAcesso(UUID codigoAcesso) {
        Reserva reserva = reservaRepository.findByCodigoAcesso(codigoAcesso)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva nao encontrada"));
        List<ReservaAdicional> adicionais = reservaAdicionalRepository.findByReservaId(reserva.getId());
        return ReservaStatusResponse.de(reserva, adicionais);
    }

    @Transactional
    public void confirmarPagamento(StatusPagamentoConsultado status) {
        Long reservaId;
        try {
            reservaId = Long.valueOf(status.externalReference());
        } catch (NumberFormatException | NullPointerException ex) {
            log.warn("external_reference invalido recebido do gateway: {}", status.externalReference());
            return;
        }

        Reserva reserva = reservaRepository.findById(reservaId).orElse(null);
        if (reserva == null) {
            log.warn("Reserva nao encontrada para confirmacao de pagamento, id={}", reservaId);
            return;
        }

        if (reserva.getStatus() != ReservaStatus.AGUARDANDO_PAGAMENTO) {
            return;
        }

        if (!status.aprovado()) {
            return;
        }

        Pagamento pagamento = pagamentoRepository.findByReservaId(reserva.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Pagamento nao encontrado para a reserva"));

        pagamento.setStatus(PagamentoStatus.PAGO);
        pagamento.setMetodo(status.metodo() != null ? status.metodo() : MetodoPagamento.PIX);
        pagamento.setPagoEm(LocalDateTime.now());
        pagamentoRepository.save(pagamento);

        reserva.setStatus(ReservaStatus.CONFIRMADA);
        reservaRepository.save(reserva);
    }

    @Transactional(readOnly = true)
    public List<ReservaAdminResponse> listarParaAdmin(ReservaStatus statusFiltro) {
        List<Reserva> reservas = statusFiltro != null
                ? reservaRepository.findByStatusOrderByDataInicioAsc(statusFiltro)
                : reservaRepository.findAllByOrderByDataInicioAsc();

        return reservas.stream()
                .map(reserva -> ReservaAdminResponse.de(reserva, reservaAdicionalRepository.findByReservaId(reserva.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservaAdminResponse buscarDetalheAdmin(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva nao encontrada"));
        List<ReservaAdicional> adicionais = reservaAdicionalRepository.findByReservaId(reserva.getId());
        return ReservaAdminResponse.de(reserva, adicionais);
    }

    @Transactional
    public void cancelar(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva nao encontrada"));

        if (reserva.getStatus() != ReservaStatus.AGUARDANDO_PAGAMENTO) {
            throw new BusinessException("Somente reservas aguardando pagamento podem ser canceladas por aqui");
        }

        reserva.setStatus(ReservaStatus.CANCELADA);
        reservaRepository.save(reserva);

        pagamentoRepository.findByReservaId(id).ifPresent(pagamento -> {
            pagamento.setStatus(PagamentoStatus.CANCELADO);
            pagamentoRepository.save(pagamento);
        });
    }
}
