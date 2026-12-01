
package br.com.sigesamu.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.sigesamu.model.Hospital;

public interface HospitalRepository
        extends JpaRepository<Hospital, Long> {

    List<Hospital> findAllByOrderByCidadeAscNomeAsc();

    List<Hospital> findByAtivoTrueOrderByCidadeAscNomeAsc();

    boolean existsByNomeIgnoreCaseAndCidadeIgnoreCase(
            String nome,
            String cidade
    );
}
