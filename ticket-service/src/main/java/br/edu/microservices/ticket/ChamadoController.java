package br.edu.microservices.ticket;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/chamados")
public class ChamadoController {
    private final ChamadoService service;
    private final HistoricoService historico;

    public ChamadoController(ChamadoService service, HistoricoService historico) {
        this.service = service;
        this.historico = historico;
    }

    @PostMapping
    public ResponseEntity<ChamadoResponse> criar(@Valid @RequestBody CriarChamadoRequest request) {
        ChamadoResponse response = service.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<ChamadoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ChamadoResponse consultar(@PathVariable @Positive Long id) {
        return service.consultar(id);
    }

    @GetMapping("/{id}/historico")
    public List<HistoricoResponse> historico(@PathVariable @Positive Long id) {
        return historico.consultar(id);
    }
}
