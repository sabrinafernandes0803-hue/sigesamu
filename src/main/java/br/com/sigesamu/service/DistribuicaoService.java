
package br.com.sigesamu.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sigesamu.model.Ambulancia;
import br.com.sigesamu.model.Distribuicao;
import br.com.sigesamu.model.Equipe;
import br.com.sigesamu.model.Ocorrencia;
import br.com.sigesamu.repository.AmbulanciaRepository;
import br.com.sigesamu.repository.DistribuicaoRepository;
import br.com.sigesamu.repository.EquipeRepository;
import br.com.sigesamu.repository.OcorrenciaRepository;

@Service
public class DistribuicaoService {

    private final DistribuicaoRepository distribuicaoRepository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final EquipeRepository equipeRepository;
    private final AmbulanciaRepository ambulanciaRepository;

    // =====================================
    // CONSTRUTOR
    // =====================================

    public DistribuicaoService(
            DistribuicaoRepository distribuicaoRepository,
            OcorrenciaRepository ocorrenciaRepository,
            EquipeRepository equipeRepository,
            AmbulanciaRepository ambulanciaRepository) {

        this.distribuicaoRepository = distribuicaoRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.equipeRepository = equipeRepository;
        this.ambulanciaRepository = ambulanciaRepository;
    }

    // =====================================
    // LISTAR DISTRIBUICOES
    // =====================================

    @Transactional(readOnly = true)
    public List<Distribuicao> listarTodas() {

        List<Distribuicao> distribuicoes =
                distribuicaoRepository
                    .findAllByOrderByDataDistribuicaoDesc();

        // Carrega os dados relacionados dentro da transacao
        for (Distribuicao distribuicao : distribuicoes) {
            distribuicao.getOcorrencia().getSolicitante();
            distribuicao.getEquipe().getNome();
            distribuicao.getAmbulancia().getIdentificacao();
        }

        return distribuicoes;
    }

    // =====================================
    // DISTRIBUIR OCORRENCIA
    // =====================================

    @Transactional
    public boolean distribuir(
            Long ocorrenciaId,
            Long equipeId,
            Long ambulanciaId) {

        // Verifica os IDs informados
        if (ocorrenciaId == null ||
            equipeId == null ||
            ambulanciaId == null) {

            return false;
        }

                
        Optional<Ocorrencia> resultadoOcorrencia =
                ocorrenciaRepository.buscarComBloqueio(
                        ocorrenciaId);

        Optional<Equipe> resultadoEquipe =
                equipeRepository.buscarComBloqueio(
                        equipeId);

        Optional<Ambulancia> resultadoAmbulancia =
                ambulanciaRepository.buscarComBloqueio(
                        ambulanciaId);


        // Verifica se todos existem
        if (resultadoOcorrencia.isEmpty() ||
            resultadoEquipe.isEmpty() ||
            resultadoAmbulancia.isEmpty()) {

            return false;
        }

        Ocorrencia ocorrencia = resultadoOcorrencia.get();
        Equipe equipe = resultadoEquipe.get();
        Ambulancia ambulancia = resultadoAmbulancia.get();

        // Verifica se a ocorrencia ja esta em atendimento
        boolean ocorrenciaOcupada =
                distribuicaoRepository
                    .existsByOcorrenciaIdAndStatus(
                        ocorrenciaId,
                        "EM_ATENDIMENTO"
                    );

        if (ocorrenciaOcupada || distribuicaoRepository.existsByOcorrenciaIdAndStatus(ocorrenciaId, "FINALIZADO")) {
            return false;
        }

        // Exige classificação e endereço antes de despachar.
        if (ocorrencia.getPrioridade() == null || ocorrencia.getPrioridade().isBlank()
                || ocorrencia.getEndereco() == null || ocorrencia.getEndereco().isBlank()
                || ocorrencia.getCidade() == null || ocorrencia.getCidade().isBlank()) return false;

        // Verifica a disponibilidade da equipe
        if (!"DISPONIVEL".equals(equipe.getStatus())) {
            return false;
        }

        // Verifica a disponibilidade da ambulancia
        if (!"DISPONIVEL".equals(ambulancia.getStatus())) {
            return false;
        }

        // Verifica distribuicoes ativas da equipe
        if (distribuicaoRepository
                .existsByEquipeIdAndStatus(
                    equipeId,
                    "EM_ATENDIMENTO")) {

            return false;
        }

        // Verifica distribuicoes ativas da ambulancia
        if (distribuicaoRepository
                .existsByAmbulanciaIdAndStatus(
                    ambulanciaId,
                    "EM_ATENDIMENTO")) {

            return false;
        }

        // Cria a distribuicao
        Distribuicao distribuicao = new Distribuicao();

        distribuicao.setOcorrencia(ocorrencia);
        distribuicao.setEquipe(equipe);
        distribuicao.setAmbulancia(ambulancia);

        distribuicao.setDataDistribuicao(
                LocalDateTime.now()
        );

        distribuicao.setStatus("EM_ATENDIMENTO");

        // Atualiza o status dos recursos
        equipe.setStatus("EM_ATENDIMENTO");
        ambulancia.setStatus("EM_ATENDIMENTO");

        // Salva no MySQL
        equipeRepository.save(equipe);
        ambulanciaRepository.save(ambulancia);
        distribuicaoRepository.save(distribuicao);

        return true;
    }

    // =====================================
    // FINALIZAR ATENDIMENTO
    // =====================================

    @Transactional
    public boolean finalizar(Long distribuicaoId) {

        Optional<Distribuicao> resultado =
        distribuicaoRepository.buscarComBloqueio(distribuicaoId);

        if (resultado.isEmpty()) {
            return false;
        }

        Distribuicao distribuicao = resultado.get();

        // Impede finalizar duas vezes
        if (!"EM_ATENDIMENTO".equals(
                distribuicao.getStatus())) {

            return false;
        }

        // Busca equipe e ambulancia vinculadas
        Equipe equipe = distribuicao.getEquipe();
        Ambulancia ambulancia = distribuicao.getAmbulancia();

        // Atualiza o status da distribuicao
        distribuicao.setStatus("FINALIZADO");

        distribuicao.setEtapa("FINALIZADO");
        distribuicao.setDataEncerramento(LocalDateTime.now());

        // Libera os recursos
        equipe.setStatus("DISPONIVEL");
        ambulancia.setStatus("DISPONIVEL");

        // Salva as alteracoes
        equipeRepository.save(equipe);
        ambulanciaRepository.save(ambulancia);
        distribuicaoRepository.save(distribuicao);

        return true;
    }

    @Transactional
    public boolean avancarEtapa(Long id) {
        var d = distribuicaoRepository.buscarComBloqueio(id).orElse(null);
        if (d == null || !"EM_ATENDIMENTO".equals(d.getStatus())) return false;
        String etapa = d.getEtapa();
        if ("DESPACHADO".equals(etapa)) d.setEtapa("EM_DESLOCAMENTO");
        else if ("EM_DESLOCAMENTO".equals(etapa)) d.setEtapa("NO_LOCAL");
        else if ("NO_LOCAL".equals(etapa)) d.setEtapa("EM_ATENDIMENTO");
        else if ("EM_ATENDIMENTO".equals(etapa) && d.getOcorrencia().getHospitalDestino() != null) d.setEtapa("ENCAMINHADO");
        else return false;
        return true;
    }
}
