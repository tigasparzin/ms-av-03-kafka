package br.edu.microservices.ticket;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.CrudRepository;

public interface HistoricoRepository extends CrudRepository<HistoricoChamado, Long> {
    List<HistoricoChamado> findByIdChamadoOrderBySequenciaAsc(Long idChamado);
    Optional<HistoricoChamado> findByIdEvento(UUID idEvento);
}
