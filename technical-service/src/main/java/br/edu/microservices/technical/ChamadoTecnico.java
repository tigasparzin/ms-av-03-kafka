package br.edu.microservices.technical;

import java.math.BigDecimal;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "chamados_tecnicos")
public class ChamadoTecnico {
    @Id private Long id;
    private Boolean encerrado;
    @Column(nullable = false, length = 255) private String nomeCliente;
    @Column(nullable = false, length = 4000) private String descricao;
    @Enumerated(EnumType.STRING) @Column(length = 5) private TipoConexao tipoConexao;
    @Column(precision = 12, scale = 3) private BigDecimal velocidadeContratada;
    @Column(precision = 12, scale = 3) private BigDecimal velocidadeInformada;
    private Boolean possuiSinal;
    @Column(length = 500) private String enderecoInstalacao;
    private Boolean necessitaVisita;

    protected ChamadoTecnico() { }
    public ChamadoTecnico(ChamadoMensagem mensagem) {
        id = mensagem.id();
        nomeCliente = mensagem.nomeCliente();
        descricao = mensagem.descricao();
        encerrado = false;
    }

    public void atualizar(AtualizarChamadoTecnicoRequest request) {
        if (request.solicitarEncerramento()) encerrado = true;
        if (request.informado("tipoConexao")) tipoConexao = request.getTipoConexao();
        if (request.informado("velocidadeContratada")) velocidadeContratada = request.getVelocidadeContratada();
        if (request.informado("velocidadeInformada")) velocidadeInformada = request.getVelocidadeInformada();
        if (request.informado("possuiSinal")) possuiSinal = request.getPossuiSinal();
        if (request.informado("enderecoInstalacao")) enderecoInstalacao = request.getEnderecoInstalacao();
        if (request.informado("necessitaVisita")) necessitaVisita = request.getNecessitaVisita();
    }

    public Long getId() { return id; }
    public String getStatus() { return Boolean.TRUE.equals(encerrado) ? "FECHADO" : "ABERTO"; }
    public String getNomeCliente() { return nomeCliente; }
    public String getDescricao() { return descricao; }
    public TipoConexao getTipoConexao() { return tipoConexao; }
    public BigDecimal getVelocidadeContratada() { return velocidadeContratada; }
    public BigDecimal getVelocidadeInformada() { return velocidadeInformada; }
    public Boolean getPossuiSinal() { return possuiSinal; }
    public String getEnderecoInstalacao() { return enderecoInstalacao; }
    public Boolean getNecessitaVisita() { return necessitaVisita; }
}
