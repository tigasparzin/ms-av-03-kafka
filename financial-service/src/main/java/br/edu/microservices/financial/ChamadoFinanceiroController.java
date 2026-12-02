package br.edu.microservices.financial;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chamados/financeiro")
public class ChamadoFinanceiroController {
    private final ChamadoFinanceiroService service;
    public ChamadoFinanceiroController(ChamadoFinanceiroService service) { this.service = service; }

    @GetMapping
    public List<ChamadoFinanceiroResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ChamadoFinanceiroResponse consultar(@PathVariable @Positive Long id) { return service.consultar(id); }

    @PutMapping("/{id}")
    public ChamadoFinanceiroResponse atualizar(@PathVariable @Positive Long id,
            @Valid @RequestBody AtualizarChamadoFinanceiroRequest request) {
        return service.atualizar(id, request);
    }
}
