package br.edu.microservices.ticket;

public class PublicacaoNaoConfirmadaException extends RuntimeException {
    private final Long idChamado;

    public PublicacaoNaoConfirmadaException(Long idChamado, Throwable cause) {
        super("Publicação do chamado " + idChamado + " não confirmada.", cause);
        this.idChamado = idChamado;
    }

    public Long getIdChamado() {
        return idChamado;
    }
}
