package br.edu.microservices.financial;

public class RetornoNaoConfirmadoException extends RuntimeException {
    private final EventoAtendimento evento;
    private final String statusLocal;
    public RetornoNaoConfirmadoException(EventoAtendimento evento, String statusLocal, Exception cause) {
        super("Retorno do atendimento " + evento.idChamado() + " não confirmado.", cause);
        this.evento=evento; this.statusLocal=statusLocal;
    }
    public EventoAtendimento getEvento() { return evento; }
    public String getStatusLocal() { return statusLocal; }
}
