package br.edu.microservices.ticket;

import java.time.Instant;
import java.util.UUID;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import tools.jackson.databind.JsonNode;

public record EventoAtendimento(@NotNull UUID idEvento, @NotNull @Positive Long idChamado,
        @NotNull Categoria origem, @NotNull Tipo tipo, @NotNull Instant dataEvento, @NotNull JsonNode dados) {
    public enum Tipo { ATUALIZADO, ENCERRADO }
}
