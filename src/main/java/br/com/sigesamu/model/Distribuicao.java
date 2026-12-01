
package br.com.sigesamu.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "distribuicoes")
public class Distribuicao {

    // =====================================
    // IDENTIFICACAO
    // =====================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =====================================
    // OCORRENCIA
    // =====================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ocorrencia_id", nullable = false)
    private Ocorrencia ocorrencia;

    // =====================================
    // EQUIPE
    // =====================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipe_id", nullable = false)
    private Equipe equipe;

    // =====================================
    // AMBULANCIA
    // =====================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ambulancia_id", nullable = false)
    private Ambulancia ambulancia;

    // =====================================
    // DATA E HORA DA DISTRIBUICAO
    // =====================================

    @Column(name = "data_distribuicao", nullable = false)
    private LocalDateTime dataDistribuicao;

    // =====================================
    // STATUS
    // =====================================

    @Column(nullable = false, length = 30)
    private String status = "EM_ATENDIMENTO";

    // =====================================
    // CONSTRUTOR
    // =====================================

    public Distribuicao() {
    }

    // =====================================
    // GETTERS E SETTERS
    // =====================================

    public Long getId() {
        return id;
    }

    public Ocorrencia getOcorrencia() {
        return ocorrencia;
    }

    public void setOcorrencia(Ocorrencia ocorrencia) {
        this.ocorrencia = ocorrencia;
    }

    public Equipe getEquipe() {
        return equipe;
    }

    public void setEquipe(Equipe equipe) {
        this.equipe = equipe;
    }

    public Ambulancia getAmbulancia() {
        return ambulancia;
    }

    public void setAmbulancia(Ambulancia ambulancia) {
        this.ambulancia = ambulancia;
    }

    public LocalDateTime getDataDistribuicao() {
        return dataDistribuicao;
    }

    public void setDataDistribuicao(
            LocalDateTime dataDistribuicao) {
        this.dataDistribuicao = dataDistribuicao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Column(length = 30)
    private String etapa = "DESPACHADO";
    private LocalDateTime dataEncerramento;
    public String getEtapa() { return "FINALIZADO".equals(status) ? "FINALIZADO" : etapa == null ? "EM_ATENDIMENTO" : etapa; }
    public void setEtapa(String etapa) { this.etapa = etapa; }
    public LocalDateTime getDataEncerramento() { return dataEncerramento; }
    public void setDataEncerramento(LocalDateTime dataEncerramento) { this.dataEncerramento = dataEncerramento; }
}
