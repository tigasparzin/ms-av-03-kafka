package br.edu.microservices.financial;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChamadoFinanceiroRepository extends CrudRepository<ChamadoFinanceiro, Long> {
    List<ChamadoFinanceiro> findAllByOrderByIdAsc();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ChamadoFinanceiro c where c.id = :id")
    Optional<ChamadoFinanceiro> buscarParaAtualizar(@Param("id") Long id);
}
