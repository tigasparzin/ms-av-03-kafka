package br.edu.microservices.technical;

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
@RequestMapping("/api/chamados/tecnico")
public class ChamadoTecnicoController {
    private final ChamadoTecnicoService service;
    public ChamadoTecnicoController(ChamadoTecnicoService service) { this.service = service; }

    @GetMapping
    public List<ChamadoTecnicoResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ChamadoTecnicoResponse consultar(@PathVariable @Positive Long id) { return service.consultar(id); }

    @PutMapping("/{id}")
    public ChamadoTecnicoResponse atualizar(@PathVariable @Positive Long id,
            @Valid @RequestBody AtualizarChamadoTecnicoRequest request) {
        return service.atualizar(id, request);
    }
}
