package br.edu.microservices.ticket;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "chamados")
public class Chamado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String nomeCliente;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 50)
    private String telefone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Categoria categoria;

    @Column(nullable = false, length = 4000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 7)
    private StatusChamado status;

    @Column(nullable = false)
    private Instant dataAbertura;

    protected Chamado() {
    }

    public Chamado(CriarChamadoRequest request) {
        nomeCliente = request.nomeCliente();
        email = request.email();
        telefone = request.telefone();
        categoria = request.categoria();
        descricao = request.descricao();
        status = StatusChamado.ABERTO;
        dataAbertura = Instant.now().truncatedTo(ChronoUnit.MILLIS);
    }

    public Long getId() { return id; }
    public String getNomeCliente() { return nomeCliente; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
    public Categoria getCategoria() { return categoria; }
    public String getDescricao() { return descricao; }
    public StatusChamado getStatus() { return status; }
    public void encerrar() { status = StatusChamado.FECHADO; }
    public Instant getDataAbertura() { return dataAbertura; }
}
