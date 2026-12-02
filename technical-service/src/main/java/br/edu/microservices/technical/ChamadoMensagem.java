package br.edu.microservices.technical;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Local contract, independent from the producer's Java package.
public record ChamadoMensagem(@NotNull @Positive Long id,
        @NotBlank @Size(max = 255) String nomeCliente,
        @NotBlank @Size(max = 4000) String descricao) {
}
