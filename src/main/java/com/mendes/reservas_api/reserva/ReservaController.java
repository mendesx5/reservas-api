package com.mendes.reservas_api.reserva;

import com.mendes.reservas_api.reserva.dto.CriarReservaRequest;
import com.mendes.reservas_api.reserva.dto.ReservaAdminResponse;
import com.mendes.reservas_api.reserva.dto.ReservaCriadaResponse;
import com.mendes.reservas_api.reserva.dto.ReservaStatusResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;

    @PostMapping("/api/public/reservas")
    public ResponseEntity<ReservaCriadaResponse> criar(@Valid @RequestBody CriarReservaRequest request) {
        ReservaCriadaResponse response = reservaService.criarReserva(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/public/reservas/{codigoAcesso}")
    public ReservaStatusResponse buscarStatus(@PathVariable UUID codigoAcesso) {
        return reservaService.buscarStatusPorCodigoAcesso(codigoAcesso);
    }

    @GetMapping("/api/admin/reservas")
    public List<ReservaAdminResponse> listar(@RequestParam(required = false) ReservaStatus status) {
        return reservaService.listarParaAdmin(status);
    }

    @GetMapping("/api/admin/reservas/{id}")
    public ReservaAdminResponse buscarDetalhe(@PathVariable Long id) {
        return reservaService.buscarDetalheAdmin(id);
    }

    @PostMapping("/api/admin/reservas/{id}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        reservaService.cancelar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/admin/reservas/{id}/confirmar-pagamento")
    public ResponseEntity<Void> confirmarPagamento(@PathVariable Long id) {
        reservaService.confirmarPagamentoManual(id, null);
        return ResponseEntity.noContent().build();
    }
}
