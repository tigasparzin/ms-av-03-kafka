package br.edu.microservices.financial;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "chamados_financeiros")
public class ChamadoFinanceiro {
    @Id private Long id;
    private Boolean encerrado;
    @Column(nullable = false, length = 255) private String nomeCliente;
    @Column(nullable = false, length = 4000) private String descricao;
    @Column(length = 100) private String numeroFatura;
    @Column(precision = 15, scale = 2) private BigDecimal valorFatura;
    private LocalDate dataVencimento;
    private LocalDate dataPagamento;
    @Enumerated(EnumType.STRING) @Column(length = 6) private FormaPagamento formaPagamento;

    protected ChamadoFinanceiro() { }
    public ChamadoFinanceiro(ChamadoMensagem mensagem) {
        id = mensagem.id();
        nomeCliente = mensagem.nomeCliente();
        descricao = mensagem.descricao();
        encerrado = false;
    }

    public void atualizar(AtualizarChamadoFinanceiroRequest request) {
        if (request.solicitarEncerramento()) encerrado = true;
        if (request.informado("numeroFatura")) numeroFatura = request.getNumeroFatura();
        if (request.informado("valorFatura")) valorFatura = request.getValorFatura();
        if (request.informado("dataVencimento")) dataVencimento = request.getDataVencimento();
        if (request.informado("dataPagamento")) dataPagamento = request.getDataPagamento();
        if (request.informado("formaPagamento")) formaPagamento = request.getFormaPagamento();
    }

    public Long getId() { return id; }
    public String getStatus() { return Boolean.TRUE.equals(encerrado) ? "FECHADO" : "ABERTO"; }
    public String getNomeCliente() { return nomeCliente; }
    public String getDescricao() { return descricao; }
    public String getNumeroFatura() { return numeroFatura; }
    public BigDecimal getValorFatura() { return valorFatura; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
}
