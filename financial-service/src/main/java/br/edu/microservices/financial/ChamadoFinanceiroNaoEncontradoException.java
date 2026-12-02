package br.edu.microservices.financial;
public class ChamadoFinanceiroNaoEncontradoException extends RuntimeException {
    public ChamadoFinanceiroNaoEncontradoException(Long id) {
        super("Chamado financeiro " + id + " não encontrado.");
    }
}
