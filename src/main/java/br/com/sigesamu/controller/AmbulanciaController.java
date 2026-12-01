
package br.com.sigesamu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.sigesamu.model.Ambulancia;
import br.com.sigesamu.service.AmbulanciaService;

@Controller
@RequestMapping("/ambulancias")
public class AmbulanciaController {

    private final AmbulanciaService service;

    public AmbulanciaController(AmbulanciaService service) {
        this.service = service;
    }

    // EXIBIR CADASTRO E LISTAGEM
    @GetMapping
    public String paginaAmbulancias(Model model) {

        model.addAttribute(
                "ambulancia", new Ambulancia());

        model.addAttribute(
                "ambulancias", service.listarTodas());

        return "ambulancias";
    }

    // CADASTRAR AMBULÂNCIA
    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute Ambulancia ambulancia) {

        boolean cadastrada = service.cadastrar(ambulancia);

        if (!cadastrada) {
            return "redirect:/ambulancias?erro";
        }

        return "redirect:/ambulancias?sucesso";
    }

    // ALTERAR STATUS
    @PostMapping("/status")
    public String alterarStatus(
            @RequestParam("id") Long id,
            @RequestParam("status") String status) {

        boolean atualizado = service.alterarStatus(id, status);

        if (!atualizado) {
            return "redirect:/ambulancias?erroStatus";
        }

        return "redirect:/ambulancias?statusAtualizado";
    }
}
