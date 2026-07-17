package com.mendes.reservas_api.financeiro;

import com.mendes.reservas_api.financeiro.dto.ResumoFinanceiroResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FinanceiroController {

    private final FinanceiroService financeiroService;

    public FinanceiroController(FinanceiroService financeiroService) {
        this.financeiroService = financeiroService;
    }

    @GetMapping("/api/admin/financeiro/resumo")
    public ResumoFinanceiroResponse resumo(@RequestParam(defaultValue = "mensal") String periodo) {
        return financeiroService.gerarResumo(periodo);
    }
}
