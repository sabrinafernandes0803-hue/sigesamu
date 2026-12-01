
package br.com.sigesamu.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.sigesamu.model.Equipe;
import br.com.sigesamu.repository.EquipeRepository;

@Service
public class EquipeService {

    private final EquipeRepository repository;

    public EquipeService(EquipeRepository repository) {
        this.repository = repository;
    }

    // CADASTRAR EQUIPE

    public Equipe cadastrar(Equipe equipe) {

        equipe.setStatus("DISPONIVEL");

        return repository.save(equipe);
    }

    // LISTAR TODAS

    public List<Equipe> listarTodas() {
        return repository.findAll();
    }

    // LISTAR DISPONIVEIS

    public List<Equipe> listarDisponiveis() {
        return repository.findByStatus("DISPONIVEL");
    }

    @org.springframework.transaction.annotation.Transactional
    public boolean alterarDisponibilidade(Long id, String status) {
        if (!java.util.Set.of("DISPONIVEL", "INDISPONIVEL").contains(status)) return false;
        var equipe = repository.buscarComBloqueio(id).orElse(null);
        if (equipe == null || "EM_ATENDIMENTO".equals(equipe.getStatus())) return false;
        equipe.setStatus(status);
        return true;
    }
}
