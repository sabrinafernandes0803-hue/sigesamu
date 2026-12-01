
package br.com.sigesamu.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sigesamu.model.Usuario;
import br.com.sigesamu.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String emailAdminOriginal;

    public UsuarioService(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${sigesamu.admin.email}")
            String emailAdminOriginal) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.emailAdminOriginal =
                normalizarEmail(emailAdminOriginal);
    }

    // =====================================
    // NORMALIZAR E-MAIL
    // =====================================

    private String normalizarEmail(String email) {

        if (email == null) {
            return "";
        }

        return email.trim()
                .toLowerCase(Locale.ROOT);
    }

    // =====================================
    // NORMALIZAR PERFIL
    // =====================================

    private String normalizarPerfil(String perfil) {

        if (perfil == null) {
            return "";
        }

        return perfil.trim()
                .toUpperCase(Locale.ROOT);
    }

    // =====================================
    // VALIDAR NOME E E-MAIL
    // =====================================

    private boolean dadosValidos(
            String nome,
            String email) {

        if (nome == null
                || nome.isBlank()
                || nome.trim().length() > 150) {
            return false;
        }

        if (email == null
                || email.isBlank()
                || email.length() > 150) {
            return false;
        }

        return email.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
        );
    }

    // =====================================
    // VALIDAR PERFIL
    // =====================================

    private boolean perfilValido(String perfil) {

        return "ADMIN".equals(perfil)
                || "ATENDENTE".equals(perfil)
                || "OPERADOR".equals(perfil);
    }

    // =====================================
    // VALIDAR SENHA
    // =====================================

    private boolean senhaValida(String senha) {

        if (senha == null || senha.length() < 8) {
            return false;
        }

        // LIMITE DE 72 BYTES DO BCRYPT
        return senha.getBytes(
                StandardCharsets.UTF_8
        ).length <= 72;
    }

    // =====================================
    // CADASTRAR USUÁRIO
    // =====================================

    @Transactional
    public boolean cadastrar(
            String nome,
            String email,
            String senha,
            String perfil) {

        email = normalizarEmail(email);
        perfil = normalizarPerfil(perfil);

        if (!dadosValidos(nome, email)
                || !senhaValida(senha)
                || !perfilValido(perfil)) {
            return false;
        }

        // RESERVAR E-MAIL DO ADMIN ORIGINAL
        if (email.equals(emailAdminOriginal)) {
            return false;
        }

        // IMPEDIR E-MAIL DUPLICADO
        if (repository.existsByEmailIgnoreCase(email)) {
            return false;
        }

        Usuario usuario = new Usuario();

        usuario.setNome(nome.trim());
        usuario.setEmail(email);

        // CRIPTOGRAFAR ANTES DE SALVAR
        usuario.setSenha(
                passwordEncoder.encode(senha)
        );

        usuario.setPerfil(perfil);
        usuario.setAtivo(true);

        repository.saveAndFlush(usuario);

        return true;
    }

    // =====================================
    // LISTAR USUÁRIOS
    // =====================================

    public List<Usuario> listarTodos() {
        return repository.findAll();
    }

    // =====================================
    // BUSCAR USUÁRIO POR ID
    // =====================================

    public Usuario buscarPorId(Long id) {

        if (id == null) {
            return null;
        }

        return repository.findById(id)
                .orElse(null);
    }

    // =====================================
    // ATUALIZAR DADOS E PERFIL
    // =====================================

    @Transactional
    public boolean atualizar(
            Long id,
            String nome,
            String email,
            String perfil,
            String emailOperador) {

        if (id == null) {
            return false;
        }

        Usuario usuario = repository.findById(id)
                .orElse(null);

        if (usuario == null) {
            return false;
        }

        email = normalizarEmail(email);
        perfil = normalizarPerfil(perfil);

        if (!dadosValidos(nome, email)
                || !perfilValido(perfil)) {
            return false;
        }

        // PROTEGER E-MAIL DO ADMIN ORIGINAL
        if (email.equals(emailAdminOriginal)) {
            return false;
        }

        boolean propriaConta =
                usuario.getEmail().equalsIgnoreCase(
                        normalizarEmail(emailOperador)
                );

        // PROTEGER ALTERAÇÕES DA PRÓPRIA CONTA
        if (propriaConta) {

            if (!usuario.getEmail()
                    .equalsIgnoreCase(email)) {
                return false;
            }

            if (!usuario.getPerfil()
                    .equals(perfil)) {
                return false;
            }
        }

        // IMPEDIR E-MAIL DUPLICADO
        Usuario usuarioMesmoEmail =
                repository.findByEmailIgnoreCase(email)
                        .orElse(null);

        if (usuarioMesmoEmail != null
                && !usuarioMesmoEmail.getId()
                        .equals(usuario.getId())) {
            return false;
        }

        // PROTEGER ÚLTIMO ADMIN ATIVO
        boolean removendoPerfilAdmin =
                "ADMIN".equals(usuario.getPerfil())
                && !"ADMIN".equals(perfil);

        if (usuario.isAtivo()
                && removendoPerfilAdmin
                && repository.countByPerfilAndAtivoTrue(
                        "ADMIN") <= 1) {
            return false;
        }

        usuario.setNome(nome.trim());
        usuario.setEmail(email);
        usuario.setPerfil(perfil);

        // NÃO ALTERAR A SENHA NA EDIÇÃO
        repository.saveAndFlush(usuario);

        return true;
    }

    // =====================================
    // REDEFINIR SENHA
    // =====================================

    @Transactional
    public boolean redefinirSenha(
            Long id,
            String novaSenha) {

        if (id == null || !senhaValida(novaSenha)) {
            return false;
        }

        Usuario usuario = repository.findById(id)
                .orElse(null);

        if (usuario == null) {
            return false;
        }

        // SALVAR NOVA SENHA COM BCRYPT
        usuario.setSenha(
                passwordEncoder.encode(novaSenha)
        );

        repository.saveAndFlush(usuario);

        return true;
    }

    // =====================================
    // ATIVAR / DESATIVAR USUÁRIO
    // =====================================

    @Transactional
    public boolean alterarStatus(
            Long id,
            boolean ativo,
            String emailOperador) {

        if (id == null) {
            return false;
        }

        Usuario usuario = repository.findById(id)
                .orElse(null);

        if (usuario == null) {
            return false;
        }

        // NÃO DESATIVAR A PRÓPRIA CONTA
        if (!ativo
                && usuario.getEmail().equalsIgnoreCase(
                        normalizarEmail(emailOperador))) {
            return false;
        }

        // PROTEGER O ÚLTIMO ADMIN ATIVO
        if (!ativo
                && usuario.isAtivo()
                && "ADMIN".equals(usuario.getPerfil())
                && repository.countByPerfilAndAtivoTrue(
                        "ADMIN") <= 1) {
            return false;
        }

        usuario.setAtivo(ativo);

        repository.saveAndFlush(usuario);

        return true;
    }
}
