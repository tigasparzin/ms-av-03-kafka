package br.edu.microservices.technical;
import java.math.BigDecimal;

public record ChamadoTecnicoResponse(Long id, String nomeCliente, String descricao, TipoConexao tipoConexao,
        BigDecimal velocidadeContratada, BigDecimal velocidadeInformada, Boolean possuiSinal,
        String enderecoInstalacao, Boolean necessitaVisita, String status) {
    public static ChamadoTecnicoResponse from(ChamadoTecnico c) {
        return new ChamadoTecnicoResponse(c.getId(), c.getNomeCliente(), c.getDescricao(), c.getTipoConexao(),
                c.getVelocidadeContratada(), c.getVelocidadeInformada(), c.getPossuiSinal(),
                c.getEnderecoInstalacao(), c.getNecessitaVisita(), c.getStatus());
    }
}
