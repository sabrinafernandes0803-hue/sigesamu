
package br.com.sigesamu.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.sigesamu.model.Distribuicao;
import jakarta.persistence.LockModeType;

public interface DistribuicaoRepository
        extends JpaRepository<Distribuicao, Long> {

    // LISTAR DISTRIBUICOES MAIS RECENTES PRIMEIRO

    List<Distribuicao> findAllByOrderByDataDistribuicaoDesc();

    // VERIFICAR SE A OCORRENCIA JA ESTA EM ATENDIMENTO

    boolean existsByOcorrenciaIdAndStatus(
            Long ocorrenciaId,
            String status);

    // VERIFICAR SE A EQUIPE ESTA EM ATENDIMENTO

    boolean existsByEquipeIdAndStatus(
            Long equipeId,
            String status);

    // VERIFICAR SE A AMBULANCIA ESTA EM ATENDIMENTO

    boolean existsByAmbulanciaIdAndStatus(
            Long ambulanciaId,
            String status);

    // BLOQUEAR DISTRIBUICAO DURANTE ALTERACOES

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Distribuicao d WHERE d.id = :id")
    Optional<Distribuicao> buscarComBloqueio(
            @Param("id") Long id);
}
