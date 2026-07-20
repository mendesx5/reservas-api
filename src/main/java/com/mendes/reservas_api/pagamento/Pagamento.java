package com.mendes.reservas_api.pagamento;

import com.mendes.reservas_api.reserva.Reserva;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagamento")
@Getter
@Setter
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reserva_id", nullable = false, unique = true)
    private Reserva reserva;

    @Column(nullable = false)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PagamentoStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private MetodoPagamento metodo;

    @Column(name = "gateway_preference_id", nullable = false, length = 100)
    private String gatewayPreferenceId;

    @Column(name = "checkout_url", nullable = false, columnDefinition = "TEXT")
    private String checkoutUrl;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "expira_em", nullable = false)
    private LocalDateTime expiraEm;

    @Column(name = "pago_em")
    private LocalDateTime pagoEm;

    public Pagamento() {
        this.criadoEm = LocalDateTime.now();
        this.status = PagamentoStatus.PENDENTE;
    }
}
