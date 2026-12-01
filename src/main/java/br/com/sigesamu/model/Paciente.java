
package br.com.sigesamu.model;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "pacientes")
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 14)
    private String cpf;

    @Column(length = 20)
    private String sus;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Column(length = 1)
    private String sexo;

    @Column(length = 20)
    private String telefone;

    @Column(length = 500)
    private String alergias;

    @Column(length = 1000)
    private String observacoes;

    @ManyToMany
    @JoinTable(
        name = "ocorrencia_paciente",
        joinColumns = @JoinColumn(name = "paciente_id"),
        inverseJoinColumns = @JoinColumn(name = "ocorrencia_id"),
        uniqueConstraints = @UniqueConstraint(
            columnNames = {"paciente_id", "ocorrencia_id"}
        )
    )
    private Set<Ocorrencia> ocorrencias = new LinkedHashSet<>();

    public Paciente() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getSus() {
        return sus;
    }

    public void setSus(String sus) {
        this.sus = sus;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getAlergias() {
        return alergias;
    }

    public void setAlergias(String alergias) {
        this.alergias = alergias;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public Set<Ocorrencia> getOcorrencias() {
        return ocorrencias;
    }

    public boolean possuiOcorrencia(Long id) {
        return id != null && ocorrencias.stream()
                .anyMatch(o -> id.equals(o.getId()));
    }

    public void vincularOcorrencia(Ocorrencia ocorrencia) {

        if (ocorrencia == null || ocorrencia.getId() == null) {
            throw new IllegalArgumentException(
                "Ocorrencia invalida."
            );
        }

        if (!possuiOcorrencia(ocorrencia.getId())) {
            ocorrencias.add(ocorrencia);
        }
    }
}
