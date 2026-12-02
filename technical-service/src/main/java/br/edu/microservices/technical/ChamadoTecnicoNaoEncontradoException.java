package br.edu.microservices.technical;
public class ChamadoTecnicoNaoEncontradoException extends RuntimeException {
    public ChamadoTecnicoNaoEncontradoException(Long id) {
        super("Chamado técnico " + id + " não encontrado.");
    }
}
