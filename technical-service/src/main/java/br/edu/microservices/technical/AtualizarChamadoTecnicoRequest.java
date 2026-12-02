package br.edu.microservices.technical;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class AtualizarChamadoTecnicoRequest {
    private final Set<String> informados = new HashSet<>();
    private String status;
    public String getStatus() { return status; }
    public void setStatus(String valor) {
        if (!"FECHADO".equals(valor)) throw new IllegalArgumentException("Status aceita somente FECHADO.");
        status = valor;
    }
    public boolean solicitarEncerramento() { return "FECHADO".equals(status); }
    private TipoConexao tipoConexao;
    @PositiveOrZero(message = "A velocidade não pode ser negativa.")
    @Digits(integer = 9, fraction = 3, message = "Use até nove dígitos inteiros e três decimais.")
    private BigDecimal velocidadeContratada;
    @PositiveOrZero(message = "A velocidade não pode ser negativa.")
    @Digits(integer = 9, fraction = 3, message = "Use até nove dígitos inteiros e três decimais.")
    private BigDecimal velocidadeInformada;
    private Boolean possuiSinal;
    @Size(max = 500, message = "O endereço deve ter até 500 caracteres.")
    @Pattern(regexp = "(?s).*\\S.*", message = "O endereço não pode estar vazio.")
    private String enderecoInstalacao;
    private Boolean necessitaVisita;

    public boolean informado(String campo) { return informados.contains(campo); }
    public TipoConexao getTipoConexao() { return tipoConexao; }
    public void setTipoConexao(TipoConexao valor) { informados.add("tipoConexao"); tipoConexao = valor; }
    public BigDecimal getVelocidadeContratada() { return velocidadeContratada; }
    public void setVelocidadeContratada(BigDecimal valor) { informados.add("velocidadeContratada"); velocidadeContratada = valor; }
    public BigDecimal getVelocidadeInformada() { return velocidadeInformada; }
    public void setVelocidadeInformada(BigDecimal valor) { informados.add("velocidadeInformada"); velocidadeInformada = valor; }
    public Boolean getPossuiSinal() { return possuiSinal; }
    public void setPossuiSinal(Boolean valor) { informados.add("possuiSinal"); possuiSinal = valor; }
    public String getEnderecoInstalacao() { return enderecoInstalacao; }
    public void setEnderecoInstalacao(String valor) { informados.add("enderecoInstalacao"); enderecoInstalacao = valor; }
    public Boolean getNecessitaVisita() { return necessitaVisita; }
    public void setNecessitaVisita(Boolean valor) { informados.add("necessitaVisita"); necessitaVisita = valor; }
}
