package com.mendes.reservas_api.reserva;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservaAdicionalRepository extends JpaRepository<ReservaAdicional, Long> {

    List<ReservaAdicional> findByReservaId(Long reservaId);

    @Query("""
            SELECT ra.adicional.nome, COALESCE(SUM(ra.precoCobrado * ra.quantidade), 0)
            FROM ReservaAdicional ra
            WHERE ra.reserva.status = com.mendes.reservas_api.reserva.ReservaStatus.CONFIRMADA
            AND ra.reserva.criadaEm BETWEEN :inicio AND :fim
            GROUP BY ra.adicional.nome
            """)
    List<Object[]> somarFaturamentoPorAdicional(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );
}
