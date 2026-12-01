
package br.com.sigesamu.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sigesamu.model.NotificacaoOcorrencia;
import br.com.sigesamu.model.Ocorrencia;
import br.com.sigesamu.repository.NotificacaoOcorrenciaRepository;

@Service
public class NotificacaoOcorrenciaService {

    private final NotificacaoOcorrenciaRepository repository;

    public NotificacaoOcorrenciaService(
            NotificacaoOcorrenciaRepository repository) {
        this.repository = repository;
    }

    // =====================================
    // CRIAR NOTIFICAÇÃO DE NOVA OCORRÊNCIA
    // =====================================

    @Transactional
    public void registrarNovaOcorrencia(Ocorrencia ocorrencia) {

        if (ocorrencia == null
                || ocorrencia.getId() == null) {
            return;
        }

        if (repository.existsByOcorrenciaId(
                ocorrencia.getId())) {
            return;
        }

        NotificacaoOcorrencia notificacao =
                new NotificacaoOcorrencia();

        notificacao.setOcorrencia(ocorrencia);
        notificacao.setCriadaEm(LocalDateTime.now());
        notificacao.setLida(false);

        repository.save(notificacao);
    }

    // =====================================
    // LISTAR NOTIFICAÇÕES NOVAS
    // =====================================

    @Transactional(readOnly = true)
    public List<NotificacaoOcorrencia> listarNaoLidas() {

        return repository
                .findByLidaFalseOrderByCriadaEmDesc();
    }

    // =====================================
    // CONTAR NOTIFICAÇÕES NOVAS
    // =====================================

    @Transactional(readOnly = true)
    public long contarNaoLidas() {

        return repository.countByLidaFalse();
    }

    // =====================================
    // MARCAR NOTIFICAÇÃO COMO LIDA
    // =====================================

    @Transactional
    public boolean marcarComoLida(Long id) {

        if (id == null) {
            return false;
        }

        NotificacaoOcorrencia notificacao =
                repository.findById(id).orElse(null);

        if (notificacao == null) {
            return false;
        }

        notificacao.setLida(true);

        repository.save(notificacao);

        return true;
    }
}
