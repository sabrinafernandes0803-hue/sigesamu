
package br.com.sigesamu.service;

import java.time.LocalDate;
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
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final OcorrenciaRepository ocorrenciaRepository;

    public PacienteService(
            PacienteRepository pacienteRepository,
            OcorrenciaRepository ocorrenciaRepository) {

        this.pacienteRepository = pacienteRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
    }

    // LISTAR TODOS OS PACIENTES

    @Transactional(readOnly = true)
    public List<Paciente> listarTodos() {

        return pacienteRepository
                .findAllByOrderByNomeAsc();
    }

    // PESQUISA POR NOME

    @Transactional(readOnly = true)
    public List<Paciente> pesquisarPorNome(String nome) {

        if (nome == null || nome.isBlank()) {
            return listarTodos();
        }

        return pacienteRepository
                .findByNomeContainingIgnoreCaseOrderByNomeAsc(
                        nome.trim());
    }

    // PESQUISA POR NOME, CPF OU CARTAO SUS

    @Transactional(readOnly = true)
    public List<Paciente> pesquisar(String pesquisa) {

        if (pesquisa == null || pesquisa.isBlank()) {
            return listarTodos();
        }

        String termo = pesquisa.trim();

        if (!termo.matches("[0-9.\\-\\s]+")) {
            return pesquisarPorNome(termo);
        }

        String documento = somenteNumeros(termo);

        if (documento.isEmpty()) {
            return pesquisarPorNome(termo);
        }

        return listarTodos().stream()
                .filter(paciente ->
                        somenteNumeros(paciente.getCpf())
                                .contains(documento)
                        ||
                        somenteNumeros(paciente.getSus())
                                .contains(documento))
                .toList();
    }

    // BUSCAR PACIENTE PELO ID

    @Transactional(readOnly = true)
    public Optional<Paciente> buscarPorId(Long id) {

        if (id == null) {
            return Optional.empty();
        }

        return pacienteRepository.findById(id);
    }

    // CADASTRAR OU ATUALIZAR PACIENTE

    @Transactional
    public Paciente salvar(
            Paciente paciente,
            Long ocorrenciaId) {

        if (paciente == null) {
            throw new IllegalArgumentException(
                    "Paciente não informado.");
        }

        String nome = limparTexto(paciente.getNome());
        String telefone = limparTexto(paciente.getTelefone());
        String sexo = limparTexto(paciente.getSexo());
        String alergias = limparTexto(paciente.getAlergias());
        String observacoes = limparTexto(paciente.getObservacoes());

        // VALIDAR NOME

        if (nome == null) {
            throw new IllegalArgumentException(
                    "O nome do paciente é obrigatório.");
        }

        validarTamanho(nome, 150, "Nome");
        validarTamanho(telefone, 20, "Telefone");
        validarTamanho(alergias, 500, "Alergias");
        validarTamanho(observacoes, 1000, "Observações");

        // VALIDAR DATA DE NASCIMENTO

        if (paciente.getDataNascimento() != null
                && paciente.getDataNascimento()
                        .isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "A data de nascimento não pode ser futura.");
        }

        // VALIDAR SEXO

        if (sexo == null
                || !Set.of("M", "F", "O", "I").contains(sexo)) {

            throw new IllegalArgumentException(
                    "Selecione uma opção válida no campo sexo.");
        }

        // NORMALIZAR DOCUMENTOS

        String cpf = normalizarDocumento(
                paciente.getCpf(), 11, "CPF");

        String sus = normalizarDocumento(
                paciente.getSus(), 15, "Cartão SUS");

        // VALIDAR OCORRENCIA

        Ocorrencia ocorrencia = ocorrenciaId == null
                ? null
                : ocorrenciaRepository.findById(ocorrenciaId)
                    .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Ocorrência não encontrada."));

        // LOCALIZAR PACIENTE EXISTENTE
        // PRESERVANDO OS VINCULOS DA US19

        Paciente destino;

        if (paciente.getId() == null) {

            destino = new Paciente();

        } else {

            destino = pacienteRepository
                    .buscarParaAtualizar(paciente.getId())
                    .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Paciente não encontrado."));
        }

        // IMPEDIR DUPLICIDADE DE DOCUMENTOS

        validarDuplicidade(
                cpf,
                sus,
                destino.getId()
        );

        // ATUALIZAR DADOS

        destino.setNome(nome);
        destino.setCpf(cpf);
        destino.setSus(sus);
        destino.setDataNascimento(
                paciente.getDataNascimento());
        destino.setSexo(sexo);
        destino.setTelefone(telefone);
        destino.setAlergias(alergias);
        destino.setObservacoes(observacoes);

        // VINCULAR NOVA OCORRENCIA SEM APAGAR AS ANTERIORES

        if (ocorrencia != null) {
            destino.vincularOcorrencia(ocorrencia);
        }

        return pacienteRepository.save(destino);
    }

    // VALIDAR DOCUMENTOS DUPLICADOS

    private void validarDuplicidade(
            String cpf,
            String sus,
            Long pacienteId) {

        if (cpf == null && sus == null) {
            return;
        }

        List<Paciente> pacientes =
                pacienteRepository.buscarPacientesComDocumentos();

        for (Paciente existente : pacientes) {

            // IGNORA O PROPRIO PACIENTE DURANTE A EDICAO

            if (pacienteId != null
                    && pacienteId.equals(existente.getId())) {

                continue;
            }

            // VERIFICAR CPF

            if (cpf != null
                    && cpf.equals(
                        somenteNumeros(existente.getCpf()))) {

                throw new IllegalArgumentException(
                        "Já existe um paciente cadastrado com este CPF. "
                        + "Pesquise o paciente existente.");
            }

            // VERIFICAR CARTAO SUS

            if (sus != null
                    && sus.equals(
                        somenteNumeros(existente.getSus()))) {

                throw new IllegalArgumentException(
                        "Já existe um paciente cadastrado com este "
                        + "Cartão SUS. Pesquise o paciente existente.");
            }
        }
    }

    // VALIDAR E NORMALIZAR DOCUMENTOS

    private String normalizarDocumento(
            String valor,
            int quantidade,
            String campo) {

        valor = limparTexto(valor);

        if (valor == null) {
            return null;
        }

        if (!valor.matches("[0-9.\\-\\s]+")) {

            throw new IllegalArgumentException(
                    campo + " deve conter apenas números "
                    + "e caracteres de formatação.");
        }

        String numeros = somenteNumeros(valor);

        if (numeros.length() != quantidade) {

            throw new IllegalArgumentException(
                    campo + " deve possuir "
                    + quantidade + " números.");
        }

        return numeros;
    }

    // REMOVER FORMATACAO DOS DOCUMENTOS

    private String somenteNumeros(String valor) {

        if (valor == null) {
            return "";
        }

        return valor.replaceAll("[^0-9]", "");
    }

    // REMOVER ESPACOS DESNECESSARIOS

    private String limparTexto(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }

    // VALIDAR TAMANHO DOS CAMPOS

    private void validarTamanho(
            String valor,
            int limite,
            String campo) {

        if (valor != null && valor.length() > limite) {

            throw new IllegalArgumentException(
                    campo + " deve possuir no máximo "
                    + limite + " caracteres.");
        }
    }
}
