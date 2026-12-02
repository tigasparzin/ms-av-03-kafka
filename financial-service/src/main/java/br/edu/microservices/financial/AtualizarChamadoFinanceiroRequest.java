package br.edu.microservices.financial;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.annotation.JsonDeserialize;

public class AtualizarChamadoFinanceiroRequest {
    private final Set<String> informados = new HashSet<>();
    private String status;
    public String getStatus() { return status; }
    public void setStatus(String valor) {
        if (!"FECHADO".equals(valor)) throw new IllegalArgumentException("Status aceita somente FECHADO.");
        status = valor;
    }
    public boolean solicitarEncerramento() { return "FECHADO".equals(status); }
    @Size(max = 100, message = "O número da fatura deve ter até 100 caracteres.")
    @Pattern(regexp = "(?s).*\\S.*", message = "O número da fatura não pode estar vazio.")
    private String numeroFatura;
    @PositiveOrZero(message = "O valor da fatura não pode ser negativo.")
    @Digits(integer = 13, fraction = 2, message = "Use até treze dígitos inteiros e duas casas decimais.")
    private BigDecimal valorFatura;
    @JsonDeserialize(using = DataFinanceiraDeserializer.class)
    private LocalDate dataVencimento;
    @JsonDeserialize(using = DataFinanceiraDeserializer.class)
    private LocalDate dataPagamento;
    private FormaPagamento formaPagamento;

    public boolean informado(String campo) { return informados.contains(campo); }
    public String getNumeroFatura() { return numeroFatura; }
    public void setNumeroFatura(String valor) { informados.add("numeroFatura"); numeroFatura = valor; }
    public BigDecimal getValorFatura() { return valorFatura; }
    public void setValorFatura(BigDecimal valor) { informados.add("valorFatura"); valorFatura = valor; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public void setDataVencimento(LocalDate valor) { informados.add("dataVencimento"); dataVencimento = valor; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public void setDataPagamento(LocalDate valor) { informados.add("dataPagamento"); dataPagamento = valor; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(FormaPagamento valor) { informados.add("formaPagamento"); formaPagamento = valor; }
}
