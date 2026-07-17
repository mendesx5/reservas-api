package com.mendes.reservas_api.local;

import com.mendes.reservas_api.common.exception.ResourceNotFoundException;
import com.mendes.reservas_api.local.dto.LocalRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocalService {

    private final LocalRepository localRepository;

    public LocalService(LocalRepository localRepository) {
        this.localRepository = localRepository;
    }

    public Local criar(LocalRequest request) {
        Local local = new Local();
        local.setNome(request.nome());
        local.setDescricao(request.descricao());
        local.setCapacidadeMax(request.capacidadeMax());
        local.setPrecoBase(request.precoBase());
        local.setAtivo(true);
        return localRepository.save(local);
    }

    public List<Local> listarAtivos() {
        return localRepository.findByAtivoTrue();
    }

    public List<Local> listarTodos() {
        return localRepository.findAll();
    }

    public Local buscarPorId(Long id) {
        return localRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Local nao encontrado"));
    }

    public Local atualizar(Long id, LocalRequest request) {
        Local local = buscarPorId(id);
        local.setNome(request.nome());
        local.setDescricao(request.descricao());
        local.setCapacidadeMax(request.capacidadeMax());
        local.setPrecoBase(request.precoBase());
        return localRepository.save(local);
    }

    public void desativar(Long id) {
        Local local = buscarPorId(id);
        local.setAtivo(false);
        localRepository.save(local);
    }
}
