
package br.com.sigesamu.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.sigesamu.model.Paciente;
import jakarta.persistence.LockModeType;

public interface PacienteRepository
        extends JpaRepository<Paciente, Long> {

    // LISTAR PACIENTES

    @EntityGraph(attributePaths = "ocorrencias")
    List<Paciente> findAllByOrderByNomeAsc();

    // PESQUISAR POR NOME

    @EntityGraph(attributePaths = "ocorrencias")
    List<Paciente> findByNomeContainingIgnoreCaseOrderByNomeAsc(
            String nome);

    // BUSCAR PACIENTE PELO ID

    @Override
    @EntityGraph(attributePaths = "ocorrencias")
    Optional<Paciente> findById(Long id);

    // CONSULTAR PACIENTES COM DOCUMENTOS

    @Query("""
        SELECT p FROM Paciente p
        WHERE p.cpf IS NOT NULL
           OR p.sus IS NOT NULL
        """)
    List<Paciente> buscarPacientesComDocumentos();

    // BLOQUEIO PARA ATUALIZACAO - US19

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Paciente p where p.id = :id")
    Optional<Paciente> buscarParaAtualizar(
            @Param("id") Long id);
}
