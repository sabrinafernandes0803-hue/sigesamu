
package br.com.sigesamu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import br.com.sigesamu.model.Equipe;
import br.com.sigesamu.service.EquipeService;

@Controller
@RequestMapping("/equipes")
public class EquipeController {

    private final EquipeService service;

    public EquipeController(EquipeService service) {
        this.service = service;
    }

    // EXIBIR CADASTRO E LISTAGEM

    @GetMapping
    public String paginaEquipes(Model model) {

        model.addAttribute("equipe", new Equipe());

        model.addAttribute(
                "equipes", service.listarTodas());

        return "equipes";
    }

    // SALVAR EQUIPE

    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute Equipe equipe) {

        if (equipe.getNome() == null ||
                equipe.getNome().isBlank()) {

            return "redirect:/equipes?erro";
        }

        service.cadastrar(equipe);

        return "redirect:/equipes?sucesso";
    }

    @PostMapping("/status")
    public String status(@org.springframework.web.bind.annotation.RequestParam Long id,
                         @org.springframework.web.bind.annotation.RequestParam String status) {
        return "redirect:/equipes?" + (service.alterarDisponibilidade(id, status) ? "sucesso" : "erro");
    }
}
