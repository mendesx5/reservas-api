package com.mendes.reservas_api.local;

import com.mendes.reservas_api.local.dto.LocalRequest;
import com.mendes.reservas_api.local.dto.LocalResponse;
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
public class LocalController {

    private final LocalService localService;

    public LocalController(LocalService localService) {
        this.localService = localService;
    }

    @GetMapping("/api/public/locais")
    public List<LocalResponse> listarPublico() {
        return localService.listarAtivos().stream()
                .map(LocalResponse::de)
                .toList();
    }

    @PostMapping("/api/admin/locais")
    public ResponseEntity<LocalResponse> criar(@Valid @RequestBody LocalRequest request) {
        Local local = localService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(LocalResponse.de(local));
    }

    @GetMapping("/api/admin/locais")
    public List<LocalResponse> listarTodos() {
        return localService.listarTodos().stream()
                .map(LocalResponse::de)
                .toList();
    }

    @PutMapping("/api/admin/locais/{id}")
    public LocalResponse atualizar(@PathVariable Long id, @Valid @RequestBody LocalRequest request) {
        return LocalResponse.de(localService.atualizar(id, request));
    }

    @DeleteMapping("/api/admin/locais/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        localService.desativar(id);
        return ResponseEntity.noContent().build();
    }
}
