package br.edu.microservices.technical;

import java.util.List;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class ChamadoTecnicoService {
    private final ChamadoTecnicoRepository repository;
    private final EntityManager entityManager;
    private final AtendimentoPublisher publisher;
    private final TransactionTemplate transactions;
    public ChamadoTecnicoService(ChamadoTecnicoRepository repository, EntityManager entityManager,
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
        entityManager.persist(new ChamadoTecnico(mensagem));
        return true;
    }

    @Transactional(readOnly = true)
    public ChamadoTecnicoResponse consultar(Long id) { return ChamadoTecnicoResponse.from(buscar(id)); }

    @Transactional(readOnly = true)
    public List<ChamadoTecnicoResponse> listar() {
        return repository.findAllByOrderByIdAsc().stream().map(ChamadoTecnicoResponse::from).toList();
    }

    public ChamadoTecnicoResponse atualizar(Long id, AtualizarChamadoTecnicoRequest request) {
        ChamadoTecnicoResponse response = transactions.execute(status -> {
            ChamadoTecnico chamado = repository.buscarParaAtualizar(id)
                    .orElseThrow(() -> new ChamadoTecnicoNaoEncontradoException(id));
            if ("FECHADO".equals(chamado.getStatus())) throw new AtendimentoEncerradoException(id);
            chamado.atualizar(request);
            return ChamadoTecnicoResponse.from(chamado);
        });
        // Local commit completes before publication; a Kafka failure never undoes the update.
        publisher.publicar(response, request.solicitarEncerramento());
        return response;
    }

    private ChamadoTecnico buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ChamadoTecnicoNaoEncontradoException(id));
    }
}
