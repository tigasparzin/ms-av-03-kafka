package br.edu.microservices.ticket;

import java.time.Instant;
import java.util.UUID;
import tools.jackson.databind.JsonNode;

public record HistoricoResponse(UUID idEvento, Long idChamado, String origem, String tipo,
        Instant dataEvento, JsonNode dados) { }
