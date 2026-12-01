
package br.com.sigesamu.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.sigesamu.model.Ambulancia;
import jakarta.persistence.LockModeType;

public interface AmbulanciaRepository
        extends JpaRepository<Ambulancia, Long> {

    List<Ambulancia> findByStatus(String status);

    boolean existsByPlacaIgnoreCase(String placa);

    // Bloqueia o registro durante a transacao
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Ambulancia a WHERE a.id = :id")
    Optional<Ambulancia> buscarComBloqueio(
            @Param("id") Long id);
}
