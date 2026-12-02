package br.edu.microservices.ticket;

public class ChamadoNaoEncontradoException extends RuntimeException {
    public ChamadoNaoEncontradoException(Long id) {
        super("Chamado " + id + " não encontrado.");
    }
}
