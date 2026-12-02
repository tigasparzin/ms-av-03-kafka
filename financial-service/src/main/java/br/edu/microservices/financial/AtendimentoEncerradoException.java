package br.edu.microservices.financial;
public class AtendimentoEncerradoException extends RuntimeException {
    public AtendimentoEncerradoException(Long id) { super("Atendimento " + id + " já encerrado."); }
}
