package br.edu.microservices.technical;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChamadoTecnicoRepository extends CrudRepository<ChamadoTecnico, Long> {
    List<ChamadoTecnico> findAllByOrderByIdAsc();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ChamadoTecnico c where c.id = :id")
    Optional<ChamadoTecnico> buscarParaAtualizar(@Param("id") Long id);
}
