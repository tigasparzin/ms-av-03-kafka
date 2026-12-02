package br.edu.microservices.ticket;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarChamadoRequest(
        @NotBlank(message = "Informe o nome do cliente.")
        @Size(max = 255, message = "O nome deve ter até 255 caracteres.")
        String nomeCliente,
        @NotBlank(message = "Informe o email.")
        @Email(message = "Informe um email válido.")
        @Size(max = 254, message = "O email deve ter até 254 caracteres.")
        String email,
        @NotBlank(message = "Informe o telefone.")
        @Size(max = 50, message = "O telefone deve ter até 50 caracteres.")
        String telefone,
        @NotNull(message = "Informe a categoria TECNICO ou FINANCEIRO.")
        Categoria categoria,
        @NotBlank(message = "Informe a descrição.")
        @Size(max = 4000, message = "A descrição deve ter até 4000 caracteres.")
        String descricao) {
}
