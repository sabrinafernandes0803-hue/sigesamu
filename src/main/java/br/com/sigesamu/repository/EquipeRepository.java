
package br.com.sigesamu.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.sigesamu.model.Equipe;
import jakarta.persistence.LockModeType;

public interface EquipeRepository
        extends JpaRepository<Equipe, Long> {

    List<Equipe> findByStatus(String status);

    // Bloqueia o registro durante a transacao
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Equipe e WHERE e.id = :id")
    Optional<Equipe> buscarComBloqueio(
            @Param("id") Long id);
}
