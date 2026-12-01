
package br.com.sigesamu.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sigesamu.model.Hospital;
import br.com.sigesamu.repository.HospitalRepository;

@Service
public class HospitalService {

    private final HospitalRepository repository;

    public HospitalService(HospitalRepository repository) {
        this.repository = repository;
    }

    // =====================================
    // LISTAR TODOS OS HOSPITAIS
    // =====================================

    public List<Hospital> listarTodos() {
        return repository.findAllByOrderByCidadeAscNomeAsc();
    }

    // =====================================
    // LISTAR HOSPITAIS ATIVOS
    // US17 - ENCAMINHAMENTO
    // =====================================

    public List<Hospital> listarAtivos() {
        return repository.findByAtivoTrueOrderByCidadeAscNomeAsc();
    }

    // =====================================
    // BUSCAR HOSPITAL
    // =====================================

    public Hospital buscarPorId(Long id) {

        if (id == null) {
            return null;
        }

        return repository.findById(id).orElse(null);
    }

    // =====================================
    // VALIDAR CAMPOS
    // =====================================

    private boolean dadosValidos(Hospital hospital) {

        return hospital != null

                && coordenadasValidas(hospital)
                && hospital.getNome() != null
                && !hospital.getNome().isBlank()
                && hospital.getNome().length() <= 150

                && hospital.getCidade() != null
                && !hospital.getCidade().isBlank()
                && hospital.getCidade().length() <= 100

                && hospital.getEndereco() != null
                && !hospital.getEndereco().isBlank()
                && hospital.getEndereco().length() <= 250

                && (hospital.getTelefone() == null
                    || hospital.getTelefone().length() <= 30)

                && (hospital.getTipoAtendimento() == null
                    || hospital.getTipoAtendimento().length() <= 40);
    }

    // =====================================
    // CADASTRAR HOSPITAL
    // =====================================

    @Transactional
    public boolean cadastrar(Hospital hospital) {

        if (!dadosValidos(hospital)) {
            return false;
        }

        String nome = hospital.getNome().trim();
        String cidade = hospital.getCidade().trim();

        if (repository.existsByNomeIgnoreCaseAndCidadeIgnoreCase(
                nome, cidade)) {
            return false;
        }

        hospital.setId(null);
        hospital.setNome(nome);
        hospital.setCidade(cidade);
        hospital.setEndereco(hospital.getEndereco().trim());
        hospital.setEstado("SP");

        if (hospital.getTelefone() != null) {
            hospital.setTelefone(hospital.getTelefone().trim());
        }

        if (hospital.getTipoAtendimento() != null) {
            hospital.setTipoAtendimento(
                    hospital.getTipoAtendimento()
                            .trim()
                            .toUpperCase(Locale.ROOT)
            );
        }

        hospital.setAtivo(true);

        repository.save(hospital);

        return true;
    }

    // =====================================
    // ATUALIZAR HOSPITAL
    // =====================================

    @Transactional
    public boolean atualizar(Long id, Hospital dados) {

        if (id == null || !dadosValidos(dados)) {
            return false;
        }

        Hospital existente = buscarPorId(id);

        if (existente == null) {
            return false;
        }

        String nome = dados.getNome().trim();
        String cidade = dados.getCidade().trim();

        // NÃO DUPLICAR OUTRO HOSPITAL
        boolean alterouIdentificacao =
                !existente.getNome().equalsIgnoreCase(nome)
                || !existente.getCidade().equalsIgnoreCase(cidade);

        if (alterouIdentificacao
                && repository.existsByNomeIgnoreCaseAndCidadeIgnoreCase(
                        nome, cidade)) {
            return false;
        }

        existente.setLatitude(dados.getLatitude());
        existente.setLongitude(dados.getLongitude());
        existente.setNome(nome);
        existente.setCidade(cidade);
        existente.setEstado("SP");
        existente.setEndereco(dados.getEndereco().trim());

        existente.setTelefone(
                dados.getTelefone() == null
                        ? ""
                        : dados.getTelefone().trim()
        );

        existente.setTipoAtendimento(
                dados.getTipoAtendimento() == null
                        ? ""
                        : dados.getTipoAtendimento()
                                .trim()
                                .toUpperCase(Locale.ROOT)
        );

        repository.save(existente);

        return true;
    }

    // =====================================
    // ATIVAR OU DESATIVAR
    // =====================================

    @Transactional
    public boolean alterarStatus(Long id, boolean ativo) {

        Hospital hospital = buscarPorId(id);

        if (hospital == null) {
            return false;
        }

        hospital.setAtivo(ativo);

        repository.save(hospital);

        return true;
    }

    private boolean coordenadasValidas(Hospital h) {
        Double a = h.getLatitude(), b = h.getLongitude();
        return (a == null && b == null) || (a != null && b != null && Double.isFinite(a) && Double.isFinite(b) && Math.abs(a) <= 90 && Math.abs(b) <= 180);
    }
}
