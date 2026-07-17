package com.mendes.reservas_api.reserva;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    Optional<Reserva> findByCodigoAcesso(UUID codigoAcesso);

    @Query("""
            SELECT r FROM Reserva r
            WHERE r.local.id = :localId
            AND r.status IN (com.mendes.reservas_api.reserva.ReservaStatus.AGUARDANDO_PAGAMENTO, com.mendes.reservas_api.reserva.ReservaStatus.CONFIRMADA)
            AND r.dataInicio < :novaFim
            AND r.dataFim > :novaInicio
            """)
    List<Reserva> buscarConflitos(
            @Param("localId") Long localId,
            @Param("novaInicio") LocalDateTime novaInicio,
            @Param("novaFim") LocalDateTime novaFim
    );

    @Query("""
            SELECT r FROM Reserva r
            JOIN FETCH r.pagamento p
            WHERE r.status = com.mendes.reservas_api.reserva.ReservaStatus.AGUARDANDO_PAGAMENTO
            AND p.expiraEm < :agora
            """)
    List<Reserva> buscarAguardandoPagamentoVencidas(@Param("agora") LocalDateTime agora);

    List<Reserva> findByStatusOrderByDataInicioAsc(ReservaStatus status);

    List<Reserva> findAllByOrderByDataInicioAsc();

    @Query("""
            SELECT COALESCE(SUM(r.valorTotal), 0) FROM Reserva r
            WHERE r.status = :status AND r.criadaEm BETWEEN :inicio AND :fim
            """)
    java.math.BigDecimal somarValorPorStatusEPeriodo(
            @Param("status") ReservaStatus status,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );

    @Query("""
            SELECT COUNT(r) FROM Reserva r
            WHERE r.status = :status AND r.criadaEm BETWEEN :inicio AND :fim
            """)
    long contarPorStatusEPeriodo(
            @Param("status") ReservaStatus status,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );
}
