
package br.com.sigesamu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ambulancias")
public class Ambulancia {

    // IDENTIFICACAO

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // DADOS DA AMBULANCIA

    @Column(nullable = false, unique = true, length = 20)
    private String placa;

    @Column(nullable = false, length = 100)
    private String identificacao;

    @Column(nullable = false, length = 50)
    private String tipo;

    @Column(nullable = false, length = 30)
    private String status = "DISPONIVEL";

    // CONSTRUTOR

    public Ambulancia() {
    }

    // GETTERS E SETTERS

    public Long getId() {
        return id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public void setIdentificacao(String identificacao) {
        this.identificacao = identificacao;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
