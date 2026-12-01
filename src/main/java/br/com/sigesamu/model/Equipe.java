
package br.com.sigesamu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "equipes")
public class Equipe {

    // IDENTIFICACAO

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // DADOS DA EQUIPE

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 500)
    private String integrantes;

    @Column(nullable = false, length = 30)
    private String status = "DISPONIVEL";

    // CONSTRUTOR

    public Equipe() {
    }

    // GETTERS E SETTERS

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getIntegrantes() {
        return integrantes;
    }

    public void setIntegrantes(String integrantes) {
        this.integrantes = integrantes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
