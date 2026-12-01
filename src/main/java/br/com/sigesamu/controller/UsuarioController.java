
package br.com.sigesamu.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.sigesamu.model.Usuario;
import br.com.sigesamu.service.UsuarioService;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // =====================================
    // LISTAGEM DE USUÁRIOS
    // =====================================

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "usuarios",
                service.listarTodos()
        );

        return "usuarios";
    }

    // =====================================
    // CADASTRAR USUÁRIO
    // =====================================

    @PostMapping("/salvar")
    public String salvar(
            @RequestParam("nome") String nome,
            @RequestParam("email") String email,
            @RequestParam("senha") String senha,
            @RequestParam("perfil") String perfil) {

        try {

            boolean cadastrado = service.cadastrar(
                    nome, email, senha, perfil
            );

            if (cadastrado) {
                return "redirect:/usuarios?sucesso";
            }

        } catch (DataIntegrityViolationException erro) {
            // E-MAIL DUPLICADO OU RESTRIÇÃO DO BANCO.
        }

        return "redirect:/usuarios?erro";
    }

    // =====================================
    // ABRIR FORMULÁRIO DE EDIÇÃO
    // =====================================

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            Authentication authentication) {

        Usuario usuario = service.buscarPorId(id);

        if (usuario == null) {
            return "redirect:/usuarios?naoEncontrado";
        }

        model.addAttribute("usuario", usuario);

        boolean propriaConta =
                usuario.getEmail().equalsIgnoreCase(
                        authentication.getName()
                );

        model.addAttribute(
                "propriaConta",
                propriaConta
        );

        return "editar-usuario";
    }

    // =====================================
    // SALVAR ALTERAÇÕES
    // =====================================

    @PostMapping("/atualizar/{id}")
    public String atualizar(
            @PathVariable Long id,
            @RequestParam("nome") String nome,
            @RequestParam("email") String email,
            @RequestParam("perfil") String perfil,
            Authentication authentication) {

        try {

            boolean atualizado = service.atualizar(
                    id,
                    nome,
                    email,
                    perfil,
                    authentication.getName()
            );

            if (atualizado) {
                return "redirect:/usuarios?atualizado";
            }

        } catch (DataIntegrityViolationException erro) {
            // RESTRIÇÃO DO BANCO.
        }

        return "redirect:/usuarios/editar/"
                + id + "?erro";
    }

    // =====================================
    // REDEFINIR SENHA
    // =====================================

    @PostMapping("/senha/{id}")
    public String redefinirSenha(
            @PathVariable Long id,
            @RequestParam("novaSenha") String novaSenha,
            @RequestParam("confirmarSenha") String confirmarSenha) {

        if (!novaSenha.equals(confirmarSenha)) {
            return "redirect:/usuarios/editar/"
                    + id + "?erroSenha";
        }

        boolean redefinida =
                service.redefinirSenha(id, novaSenha);

        if (!redefinida) {
            return "redirect:/usuarios/editar/"
                    + id + "?erroSenha";
        }

        return "redirect:/usuarios/editar/"
                + id + "?senhaAtualizada";
    }

    // =====================================
    // ATIVAR / DESATIVAR
    // =====================================

    @PostMapping("/status")
    public String alterarStatus(
            @RequestParam("id") Long id,
            @RequestParam("ativo") boolean ativo,
            Authentication authentication) {

        boolean atualizado = service.alterarStatus(
                id,
                ativo,
                authentication.getName()
        );

        if (atualizado) {
            return "redirect:/usuarios?statusAtualizado";
        }

        return "redirect:/usuarios?erroStatus";
    }
}
