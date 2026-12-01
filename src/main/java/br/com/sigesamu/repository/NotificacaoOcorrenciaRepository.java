
package br.com.sigesamu.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.sigesamu.model.NotificacaoOcorrencia;

public interface NotificacaoOcorrenciaRepository
        extends JpaRepository<NotificacaoOcorrencia, Long> {

    @EntityGraph(attributePaths = "ocorrencia")
    List<NotificacaoOcorrencia>
        findByLidaFalseOrderByCriadaEmDesc();

    long countByLidaFalse();

    boolean existsByOcorrenciaId(Long ocorrenciaId);
}
