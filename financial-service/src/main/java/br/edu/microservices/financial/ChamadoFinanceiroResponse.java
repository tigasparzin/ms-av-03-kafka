package br.edu.microservices.financial;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ChamadoFinanceiroResponse(Long id, String nomeCliente, String descricao, String numeroFatura,
        BigDecimal valorFatura, LocalDate dataVencimento, LocalDate dataPagamento, FormaPagamento formaPagamento, String status) {
    public static ChamadoFinanceiroResponse from(ChamadoFinanceiro c) {
        return new ChamadoFinanceiroResponse(c.getId(), c.getNomeCliente(), c.getDescricao(), c.getNumeroFatura(),
                c.getValorFatura(), c.getDataVencimento(), c.getDataPagamento(), c.getFormaPagamento(), c.getStatus());
    }
}
