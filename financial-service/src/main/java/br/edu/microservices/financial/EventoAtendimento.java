package br.edu.microservices.financial;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
public record EventoAtendimento(UUID idEvento, Long idChamado, String origem, String tipo,
        Instant dataEvento, Map<String,Object> dados) { }
