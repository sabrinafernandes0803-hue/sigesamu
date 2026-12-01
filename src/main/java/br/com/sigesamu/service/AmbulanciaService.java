
package br.com.sigesamu.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sigesamu.model.Ambulancia;
import br.com.sigesamu.repository.AmbulanciaRepository;

@Service
public class AmbulanciaService {

    private final AmbulanciaRepository repository;

    public AmbulanciaService(
            AmbulanciaRepository repository) {
        this.repository = repository;
    }

    // CADASTRAR AMBULÂNCIA
    @Transactional
    public boolean cadastrar(Ambulancia ambulancia) {

        if (ambulancia.getPlaca() == null ||
                ambulancia.getPlaca().isBlank()) {
            return false;
        }

        if (ambulancia.getIdentificacao() == null ||
                ambulancia.getIdentificacao().isBlank()) {
            return false;
        }

        if (ambulancia.getTipo() == null ||
                ambulancia.getTipo().isBlank()) {
            return false;
        }

        String placa = ambulancia.getPlaca()
                .trim()
                .toUpperCase();

        if (repository.existsByPlacaIgnoreCase(placa)) {
            return false;
        }

        String status = ambulancia.getStatus();

        if (status == null || status.isBlank()) {
            status = "DISPONIVEL";
        }

        if (!status.equals("DISPONIVEL") &&
            !status.equals("INDISPONIVEL") &&
            !status.equals("MANUTENCAO")) {
            return false;
        }

        ambulancia.setPlaca(placa);
        ambulancia.setStatus(status);

        repository.save(ambulancia);

        return true;
    }

    // LISTAR TODAS
    @Transactional(readOnly = true)
    public List<Ambulancia> listarTodas() {
        return repository.findAll();
    }

    // LISTAR DISPONÍVEIS
    @Transactional(readOnly = true)
    public List<Ambulancia> listarDisponiveis() {
        return repository.findByStatus("DISPONIVEL");
    }

    // ALTERAR STATUS MANUALMENTE
    @Transactional
    public boolean alterarStatus(Long id, String novoStatus) {

        if (id == null || novoStatus == null) {
            return false;
        }

        // Somente estes status podem ser definidos manualmente.
        if (!novoStatus.equals("DISPONIVEL") &&
            !novoStatus.equals("INDISPONIVEL") &&
            !novoStatus.equals("MANUTENCAO")) {
            return false;
        }

        // Bloqueia a ambulância durante a alteração.
        Optional<Ambulancia> resultado =
                repository.buscarComBloqueio(id);

        if (resultado.isEmpty()) {
            return false;
        }

        Ambulancia ambulancia = resultado.get();

        // Uma ambulância em atendimento não pode
        // ser liberada manualmente.
        if ("EM_ATENDIMENTO".equals(ambulancia.getStatus())) {
            return false;
        }

        ambulancia.setStatus(novoStatus);

        repository.save(ambulancia);

        return true;
    }
}
