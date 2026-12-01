
package br.com.sigesamu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

    // =====================================
    // IDENTIFICADOR
    // =====================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =====================================
    // DADOS DO USUÁRIO
    // =====================================

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(
        nullable = false,
        unique = true,
        length = 150
    )
    private String email;

    // ARMAZENA O HASH DA SENHA (BCRYPT)
    @Column(nullable = false, length = 255)
    private String senha;

    // PERFIS: ADMIN, ATENDENTE OU OPERADOR
    @Column(nullable = false, length = 20)
    private String perfil = "ATENDENTE";

    // CONTROLE DE USUÁRIO ATIVO
    @Column(nullable = false)
    private boolean ativo = true;

    // =====================================
    // CONSTRUTOR OBRIGATÓRIO DO JPA
    // =====================================

    public Usuario() {
    }

    // =====================================
    // GETTERS E SETTERS
    // =====================================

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
