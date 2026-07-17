package com.mendes.reservas_api.pagamento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    Optional<Pagamento> findByReservaId(Long reservaId);

    @Query("""
            SELECT p.metodo, COALESCE(SUM(p.valor), 0)
            FROM Pagamento p
            WHERE p.status = com.mendes.reservas_api.pagamento.PagamentoStatus.PAGO
            AND p.pagoEm BETWEEN :inicio AND :fim
            GROUP BY p.metodo
            """)
    List<Object[]> somarFaturamentoPorMetodo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );
}
