
package br.com.sigesamu.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.sigesamu.model.Encaminhamento;

public interface EncaminhamentoRepository
        extends JpaRepository<Encaminhamento, Long> {

    @EntityGraph(attributePaths = {
        "paciente",
        "ocorrencia",
        "hospital"
    })
    List<Encaminhamento> findAllByOrderByDataHoraDesc();
}
