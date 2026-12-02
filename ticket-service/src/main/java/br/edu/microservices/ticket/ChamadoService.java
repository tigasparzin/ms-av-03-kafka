package br.edu.microservices.ticket;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.Map;

@Service
public class ChamadoService {
    private final ChamadoRepository repository;
    private final ChamadoPublisher publisher;
    private final HistoricoService historico;
    private final TransactionTemplate transactions;

    public ChamadoService(ChamadoRepository repository, ChamadoPublisher publisher,
            HistoricoService historico, PlatformTransactionManager manager) {
        this.repository = repository;
        this.publisher = publisher;
        this.historico = historico;
        this.transactions = new TransactionTemplate(manager);
    }

    public ChamadoResponse criar(CriarChamadoRequest request) {
        // Opening and its history share one local transaction, committed before Kafka.
        ChamadoResponse chamado = transactions.execute(status -> {
            ChamadoResponse novo = ChamadoResponse.from(repository.save(new Chamado(request)));
            historico.registrarLocal(novo, "ABERTO", novo);
            return novo;
        });
        String topico;
        try {
            topico = publisher.publicar(chamado);
        } catch (PublicacaoNaoConfirmadaException exception) {
            historico.registrarLocal(chamado, "PUBLICACAO_NAO_CONFIRMADA", Map.of("publicacao", "NAO_CONFIRMADA"));
            throw exception;
        }
        historico.registrarLocal(chamado, "ENCAMINHADO", Map.of("topico", topico, "confirmado", true));
        return chamado;
    }

    @Transactional(readOnly = true)
    public ChamadoResponse consultar(Long id) {
        return ChamadoResponse.from(repository.findById(id)
                .orElseThrow(() -> new ChamadoNaoEncontradoException(id)));
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponse> listar() {
        return repository.findAllByOrderByIdAsc().stream().map(ChamadoResponse::from).toList();
    }
}
