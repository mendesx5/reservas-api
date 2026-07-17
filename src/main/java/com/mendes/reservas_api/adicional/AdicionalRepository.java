package com.mendes.reservas_api.adicional;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdicionalRepository extends JpaRepository<Adicional, Long> {

    List<Adicional> findByAtivoTrue();

    List<Adicional> findByIdInAndAtivoTrue(List<Long> ids);
}
