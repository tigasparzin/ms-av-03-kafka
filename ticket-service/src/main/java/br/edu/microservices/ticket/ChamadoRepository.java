package br.edu.microservices.ticket;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChamadoRepository extends CrudRepository<Chamado, Long> {
    List<Chamado> findAllByOrderByIdAsc();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Chamado c where c.id = :id")
    Optional<Chamado> buscarParaAtualizar(@Param("id") Long id);
}
