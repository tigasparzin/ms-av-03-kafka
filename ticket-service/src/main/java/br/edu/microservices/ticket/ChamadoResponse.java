package br.edu.microservices.ticket;

import java.time.Instant;

public record ChamadoResponse(Long id, String nomeCliente, String email, String telefone,
        Categoria categoria, String descricao, StatusChamado status, Instant dataAbertura) {

    public static ChamadoResponse from(Chamado chamado) {
        return new ChamadoResponse(chamado.getId(), chamado.getNomeCliente(), chamado.getEmail(),
                chamado.getTelefone(), chamado.getCategoria(), chamado.getDescricao(),
                chamado.getStatus(), chamado.getDataAbertura());
    }
}
