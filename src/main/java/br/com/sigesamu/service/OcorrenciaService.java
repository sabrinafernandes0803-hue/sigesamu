
package br.com.sigesamu.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sigesamu.model.Ocorrencia;
import br.com.sigesamu.model.Paciente;
import br.com.sigesamu.repository.OcorrenciaRepository;
import br.com.sigesamu.repository.PacienteRepository;

@Service
public class OcorrenciaService {

    private final OcorrenciaRepository repository;
    private final PacienteRepository pacienteRepository;
    private final NotificacaoOcorrenciaService notificacaoService;

    public OcorrenciaService(
            OcorrenciaRepository repository,
            PacienteRepository pacienteRepository,
            NotificacaoOcorrenciaService notificacaoService) {

        this.repository = repository;
        this.pacienteRepository = pacienteRepository;
        this.notificacaoService = notificacaoService;
    }

    // =====================================
    // US01 - CADASTRAR OCORRENCIA
    // =====================================

    @Transactional
    public Ocorrencia salvar(Ocorrencia ocorrencia) {

        return salvar(ocorrencia, null);
    }

    @Transactional
    public Ocorrencia salvar(
            Ocorrencia ocorrencia,
            Long pacienteId) {

        validarOcorrencia(ocorrencia);

        Paciente paciente = null;

        // LOCALIZAR E BLOQUEAR PACIENTE PARA ATUALIZACAO

        if (pacienteId != null) {

            paciente = pacienteRepository
                    .buscarParaAtualizar(pacienteId)
                    .orElseThrow(() ->
                        new IllegalArgumentException(
                            "Paciente não encontrado. "
                            + "Selecione um paciente válido."));
        }

        // CRIAR NOVA OCORRENCIA

        Ocorrencia nova = new Ocorrencia();

        nova.setSolicitante(
                ocorrencia.getSolicitante().trim());

        nova.setTelefone(
                ocorrencia.getTelefone().trim());

        nova.setDataHora(
                ocorrencia.getDataHora());

        nova.setTipoOcorrencia(
                ocorrencia.getTipoOcorrencia());

        nova.setDescricao(
                ocorrencia.getDescricao().trim());

        Ocorrencia salva = repository.save(nova);

        // US19 - VINCULAR PACIENTE A OCORRENCIA

        if (paciente != null) {

            paciente.vincularOcorrencia(salva);

            pacienteRepository.save(paciente);
        }

        // US18 - NOTIFICACAO AUTOMATICA

        notificacaoService.registrarNovaOcorrencia(salva);

        return salva;
    }

    // =====================================
    // VALIDAR DADOS DA OCORRENCIA
    // =====================================

    private void validarOcorrencia(Ocorrencia ocorrencia) {

        if (ocorrencia == null) {

            throw new IllegalArgumentException(
                    "Ocorrência não informada.");
        }

        validarCampoObrigatorio(
                ocorrencia.getSolicitante(),
                150,
                "Nome do solicitante");

        validarCampoObrigatorio(
                ocorrencia.getTelefone(),
                20,
                "Telefone de contato");

        validarCampoObrigatorio(
                ocorrencia.getDescricao(),
                2000,
                "Descrição da ocorrência");

        if (ocorrencia.getDataHora() == null) {

            throw new IllegalArgumentException(
                    "Informe a data e hora da ocorrência.");
        }

        if (ocorrencia.getTipoOcorrencia() == null
                || !Set.of(
                    "clinico",
                    "trauma",
                    "obstetrico",
                    "psiquiatrico",
                    "outros"
                ).contains(ocorrencia.getTipoOcorrencia())) {

            throw new IllegalArgumentException(
                    "Selecione um tipo de ocorrência válido.");
        }
    }

    private void validarCampoObrigatorio(
            String valor,
            int limite,
            String campo) {

        if (valor == null || valor.isBlank()) {

            throw new IllegalArgumentException(
                    campo + " é obrigatório.");
        }

        if (valor.trim().length() > limite) {

            throw new IllegalArgumentException(
                    campo + " deve possuir no máximo "
                    + limite + " caracteres.");
        }
    }

    // =====================================
    // LISTAR TODAS AS OCORRENCIAS
    // =====================================

    public List<Ocorrencia> listarTodas() {

        return repository.findAll();
    }

    // =====================================
    // PESQUISAR PELO SOLICITANTE
    // =====================================

    public List<Ocorrencia> pesquisarPorSolicitante(
            String nome) {

        return repository
                .findBySolicitanteContainingIgnoreCase(nome);
    }

    // =====================================
    // BUSCAR OCORRENCIA PELO ID
    // =====================================

    public Optional<Ocorrencia> buscarPorId(Long id) {

        return repository.findById(id);
    }

    // =====================================
    // ATUALIZAR DADOS DA OCORRENCIA
    // =====================================

    @Transactional
    public boolean atualizar(
            Long id,
            Ocorrencia dados) {

        Optional<Ocorrencia> resultado =
                repository.findById(id);

        if (resultado.isEmpty()) {
            return false;
        }

        Ocorrencia existente = resultado.get();

        existente.setSolicitante(
                dados.getSolicitante());

        existente.setTelefone(
                dados.getTelefone());

        existente.setDataHora(
                dados.getDataHora());

        existente.setTipoOcorrencia(
                dados.getTipoOcorrencia());

        existente.setDescricao(
                dados.getDescricao());

        // PRESERVA CLASSIFICACAO, LOCALIZACAO,
        // PACIENTES E HOSPITAL DE DESTINO

        repository.save(existente);

        return true;
    }

    // =====================================
    // US02 - CLASSIFICAR OCORRENCIA
    // =====================================

    @Transactional
    public boolean classificar(
            Long id,
            String prioridade,
            String observacao) {

        Optional<Ocorrencia> resultado =
                repository.findById(id);

        if (resultado.isEmpty()) {
            return false;
        }

        if (prioridade == null
                || !(prioridade.equals("VERMELHO")
                || prioridade.equals("LARANJA")
                || prioridade.equals("AMARELO")
                || prioridade.equals("VERDE"))) {

            return false;
        }

        Ocorrencia ocorrencia = resultado.get();

        ocorrencia.setPrioridade(prioridade);

        ocorrencia.setObservacaoClassificacao(
                observacao);

        repository.save(ocorrencia);

        return true;
    }

    // =====================================
    // US03 - SALVAR LOCALIZACAO
    // =====================================

    @Transactional
    public boolean salvarLocalizacao(
            Long id,
            String endereco,
            String numero,
            String bairro,
            String cidade,
            String estado,
            String cep,
            String pontoReferencia) {

        Optional<Ocorrencia> resultado =
                repository.findById(id);

        if (resultado.isEmpty()) {
            return false;
        }

        if (endereco == null || endereco.isBlank()
                || bairro == null || bairro.isBlank()
                || cidade == null || cidade.isBlank()
                || estado == null || estado.isBlank()) {

            return false;
        }

        Ocorrencia ocorrencia = resultado.get();

        ocorrencia.setEndereco(endereco.trim());

        ocorrencia.setNumero(
                numero == null
                    ? null
                    : numero.trim());

        ocorrencia.setBairro(bairro.trim());

        ocorrencia.setCidade(cidade.trim());

        ocorrencia.setEstado(
                estado.trim().toUpperCase());

        ocorrencia.setCep(
                cep == null
                    ? null
                    : cep.trim());

        ocorrencia.setPontoReferencia(
                pontoReferencia == null
                    ? null
                    : pontoReferencia.trim());

        repository.save(ocorrencia);

        return true;
    }
}
