
package br.com.sigesamu.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.sigesamu.model.Ocorrencia;
import jakarta.persistence.LockModeType;

public interface OcorrenciaRepository
        extends JpaRepository<Ocorrencia, Long> {

    List<Ocorrencia> findBySolicitanteContainingIgnoreCase(
            String solicitante
    );


@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT o FROM Ocorrencia o WHERE o.id = :id")
Optional<Ocorrencia> buscarComBloqueio(
        @Param("id") Long id);
}