package com.mendes.reservas_api.adicional;

import com.mendes.reservas_api.adicional.dto.AdicionalRequest;
import com.mendes.reservas_api.adicional.dto.AdicionalResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AdicionalController {

    private final AdicionalService adicionalService;

    public AdicionalController(AdicionalService adicionalService) {
        this.adicionalService = adicionalService;
    }

    @GetMapping("/api/public/adicionais")
    public List<AdicionalResponse> listarPublico() {
        return adicionalService.listarAtivos().stream()
                .map(AdicionalResponse::de)
                .toList();
    }

    @PostMapping("/api/admin/adicionais")
    public ResponseEntity<AdicionalResponse> criar(@Valid @RequestBody AdicionalRequest request) {
        Adicional adicional = adicionalService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(AdicionalResponse.de(adicional));
    }

    @GetMapping("/api/admin/adicionais")
    public List<AdicionalResponse> listarTodos() {
        return adicionalService.listarTodos().stream()
                .map(AdicionalResponse::de)
                .toList();
    }

    @PutMapping("/api/admin/adicionais/{id}")
    public AdicionalResponse atualizar(@PathVariable Long id, @Valid @RequestBody AdicionalRequest request) {
        return AdicionalResponse.de(adicionalService.atualizar(id, request));
    }

    @DeleteMapping("/api/admin/adicionais/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        adicionalService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
