package br.edu.microservices.technical;
public class AtendimentoEncerradoException extends RuntimeException {
    public AtendimentoEncerradoException(Long id) { super("Atendimento " + id + " já encerrado."); }
}
