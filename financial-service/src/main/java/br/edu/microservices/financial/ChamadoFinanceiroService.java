package br.edu.microservices.financial;

import java.util.List;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class ChamadoFinanceiroService {
    private final ChamadoFinanceiroRepository repository;
    private final EntityManager entityManager;
    private final AtendimentoPublisher publisher;
    private final TransactionTemplate transactions;
    public ChamadoFinanceiroService(ChamadoFinanceiroRepository repository, EntityManager entityManager,
            AtendimentoPublisher publisher, PlatformTransactionManager manager) {
        this.repository = repository;
        this.entityManager = entityManager;
        this.publisher = publisher;
        this.transactions = new TransactionTemplate(manager);
    }

    @Transactional
    public boolean receber(ChamadoMensagem mensagem) {
        if (repository.existsById(mensagem.id())) return false;
        // An assigned ID must be inserted, never merged over an existing attendance.
        entityManager.persist(new ChamadoFinanceiro(mensagem));
        return true;
    }

    @Transactional(readOnly = true)
    public ChamadoFinanceiroResponse consultar(Long id) { return ChamadoFinanceiroResponse.from(buscar(id)); }

    @Transactional(readOnly = true)
    public List<ChamadoFinanceiroResponse> listar() {
        return repository.findAllByOrderByIdAsc().stream().map(ChamadoFinanceiroResponse::from).toList();
    }

    public ChamadoFinanceiroResponse atualizar(Long id, AtualizarChamadoFinanceiroRequest request) {
        ChamadoFinanceiroResponse response = transactions.execute(status -> {
            ChamadoFinanceiro chamado = repository.buscarParaAtualizar(id)
                    .orElseThrow(() -> new ChamadoFinanceiroNaoEncontradoException(id));
            if ("FECHADO".equals(chamado.getStatus())) throw new AtendimentoEncerradoException(id);
            chamado.atualizar(request);
            return ChamadoFinanceiroResponse.from(chamado);
        });
        // Local commit completes before publication; a Kafka failure never undoes the update.
        publisher.publicar(response, request.solicitarEncerramento());
        return response;
    }

    private ChamadoFinanceiro buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ChamadoFinanceiroNaoEncontradoException(id));
    }
}
