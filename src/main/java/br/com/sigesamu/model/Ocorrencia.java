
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
@Table(name = "ocorrencias")
public class Ocorrencia {

    // IDENTIFICACAO

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // DADOS DA OCORRENCIA

    @Column(nullable = false)
    private String solicitante;

    @Column(nullable = false)
    private String telefone;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false)
    private String tipoOcorrencia;

    @Column(nullable = false, length = 2000)
    private String descricao;

    // CLASSIFICACAO - US02

    @Column(name = "prioridade", length = 30)
    private String prioridade;

    @Column(name = "observacao_classificacao", length = 1000)
    private String observacaoClassificacao;

    // LOCALIZACAO - US03

    @Column(name = "endereco", length = 200)
    private String endereco;

    @Column(name = "numero", length = 20)
    private String numero;

    @Column(name = "bairro", length = 100)
    private String bairro;

    @Column(name = "cidade", length = 100)
    private String cidade;

    @Column(name = "estado", length = 2)
    private String estado;

    @Column(name = "cep", length = 9)
    private String cep;

    @Column(name = "ponto_referencia", length = 500)
    private String pontoReferencia;

    // ENCAMINHAMENTO - US17

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id")
    private Hospital hospitalDestino;

    // CONSTRUTOR

    public Ocorrencia() {
    }

    // GETTERS E SETTERS

    public Long getId() {
        return id;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(String solicitante) {
        this.solicitante = solicitante;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getTipoOcorrencia() {
        return tipoOcorrencia;
    }

    public void setTipoOcorrencia(String tipoOcorrencia) {
        this.tipoOcorrencia = tipoOcorrencia;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(String prioridade) {
        this.prioridade = prioridade;
    }

    public String getObservacaoClassificacao() {
        return observacaoClassificacao;
    }

    public void setObservacaoClassificacao(
            String observacaoClassificacao) {
        this.observacaoClassificacao =
                observacaoClassificacao;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getPontoReferencia() {
        return pontoReferencia;
    }

    public void setPontoReferencia(String pontoReferencia) {
        this.pontoReferencia = pontoReferencia;
    }

    // HOSPITAL DE DESTINO

    public Hospital getHospitalDestino() {
        return hospitalDestino;
    }

    public void setHospitalDestino(Hospital hospitalDestino) {
        this.hospitalDestino = hospitalDestino;
    }

    private Double latitude;
    private Double longitude;
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
}
