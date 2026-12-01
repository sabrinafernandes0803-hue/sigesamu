
package br.com.sigesamu.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sigesamu.model.Encaminhamento;
import br.com.sigesamu.model.Hospital;
import br.com.sigesamu.model.Ocorrencia;
import br.com.sigesamu.model.Paciente;
import br.com.sigesamu.repository.EncaminhamentoRepository;
import br.com.sigesamu.repository.HospitalRepository;
import br.com.sigesamu.repository.OcorrenciaRepository;
import br.com.sigesamu.repository.PacienteRepository;

@Service
public class EncaminhamentoService {

    private final EncaminhamentoRepository repository;
    private final PacienteRepository pacienteRepository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final HospitalRepository hospitalRepository;

    public EncaminhamentoService(
            EncaminhamentoRepository repository,
            PacienteRepository pacienteRepository,
            OcorrenciaRepository ocorrenciaRepository,
            HospitalRepository hospitalRepository) {

        this.repository = repository;
        this.pacienteRepository = pacienteRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.hospitalRepository = hospitalRepository;
    }

    // CONSULTAR HISTORICO

    @Transactional(readOnly = true)
    public List<Encaminhamento> listarTodos() {

        return repository.findAllByOrderByDataHoraDesc();
    }

    // REGISTRAR ENCAMINHAMENTO

    @Transactional
    public boolean registrar(
            Long pacienteId,
            Long ocorrenciaId,
            Long hospitalId,
            String observacoes) {

        if (pacienteId == null
                || ocorrenciaId == null
                || hospitalId == null) {

            return false;
        }

        Paciente paciente = pacienteRepository
                .buscarParaAtualizar(pacienteId)
                .orElse(null);

        Ocorrencia ocorrencia = ocorrenciaRepository
                .findById(ocorrenciaId)
                .orElse(null);

        Hospital hospital = hospitalRepository
                .findById(hospitalId)
                .orElse(null);

        // CONFERE OS REGISTROS

        if (paciente == null
                || ocorrencia == null
                || hospital == null) {

            return false;
        }

        // HOSPITAL PRECISA ESTAR ATIVO

        if (!hospital.isAtivo()) {
            return false;
        }

        // VALIDA O VINCULO ENTRE PACIENTE E OCORRENCIA

        if (!paciente.possuiOcorrencia(ocorrenciaId)) {
            return false;
        }

        if (observacoes != null
                && observacoes.length() > 1000) {

            return false;
        }

        Encaminhamento encaminhamento =
                new Encaminhamento();

        encaminhamento.setPaciente(paciente);
        encaminhamento.setOcorrencia(ocorrencia);
        encaminhamento.setHospital(hospital);

        encaminhamento.setDataHora(
                LocalDateTime.now()
        );

        encaminhamento.setObservacoes(
                observacoes == null
                        ? ""
                        : observacoes.trim()
        );

        repository.save(encaminhamento);

        return true;
    }
}
