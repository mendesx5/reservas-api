package com.mendes.reservas_api.adicional;

import com.mendes.reservas_api.adicional.dto.AdicionalRequest;
import com.mendes.reservas_api.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdicionalService {

    private final AdicionalRepository adicionalRepository;

    public AdicionalService(AdicionalRepository adicionalRepository) {
        this.adicionalRepository = adicionalRepository;
    }

    public Adicional criar(AdicionalRequest request) {
        Adicional adicional = new Adicional();
        adicional.setNome(request.nome());
        adicional.setDescricao(request.descricao());
        adicional.setPreco(request.preco());
        adicional.setAtivo(true);
        return adicionalRepository.save(adicional);
    }

    public List<Adicional> listarAtivos() {
        return adicionalRepository.findByAtivoTrue();
    }

    public List<Adicional> listarTodos() {
        return adicionalRepository.findAll();
    }

    public Adicional buscarPorId(Long id) {
        return adicionalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Adicional nao encontrado"));
    }

    public List<Adicional> buscarAtivosPorIds(List<Long> ids) {
        return adicionalRepository.findByIdInAndAtivoTrue(ids);
    }

    public Adicional atualizar(Long id, AdicionalRequest request) {
        Adicional adicional = buscarPorId(id);
        adicional.setNome(request.nome());
        adicional.setDescricao(request.descricao());
        adicional.setPreco(request.preco());
        return adicionalRepository.save(adicional);
    }

    public void desativar(Long id) {
        Adicional adicional = buscarPorId(id);
        adicional.setAtivo(false);
        adicionalRepository.save(adicional);
    }
}
