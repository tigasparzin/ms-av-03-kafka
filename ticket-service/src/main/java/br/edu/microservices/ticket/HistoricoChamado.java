package br.edu.microservices.ticket;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.*;

@Entity
@Table(name = "historico_chamados")
public class HistoricoChamado {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long sequencia;
    @Column(nullable = false, unique = true) private UUID idEvento;
    @Column(nullable = false) private Long idChamado;
    @Column(nullable = false, length = 10) private String origem;
    @Column(nullable = false, length = 30) private String tipo;
    @Column(nullable = false) private Instant dataEvento;
    @Lob @Column(nullable = false) private String dados;
    protected HistoricoChamado() { }
    public HistoricoChamado(UUID idEvento, Long idChamado, String origem, String tipo, Instant dataEvento, String dados) {
        this.idEvento=idEvento; this.idChamado=idChamado; this.origem=origem;
        this.tipo=tipo; this.dataEvento=dataEvento.truncatedTo(java.time.temporal.ChronoUnit.MILLIS); this.dados=dados;
    }
    public UUID getIdEvento() { return idEvento; }
    public Long getIdChamado() { return idChamado; }
    public String getOrigem() { return origem; }
    public String getTipo() { return tipo; }
    public Instant getDataEvento() { return dataEvento; }
    public String getDados() { return dados; }
}
