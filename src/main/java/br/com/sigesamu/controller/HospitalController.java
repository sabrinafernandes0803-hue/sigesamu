
package br.com.sigesamu.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.sigesamu.model.Hospital;
import br.com.sigesamu.service.HospitalService;

@Controller
@RequestMapping("/hospitais")
public class HospitalController {

    private final HospitalService service;

    public HospitalController(HospitalService service) {
        this.service = service;
    }

    // =====================================
    // LISTAR E CADASTRAR
    // =====================================

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "hospitais",
                service.listarTodos()
        );

        model.addAttribute(
                "hospital",
                new Hospital()
        );

        return "hospitais";
    }

    // =====================================
    // SALVAR NOVO HOSPITAL
    // =====================================

    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute Hospital hospital) {

        try {

            if (service.cadastrar(hospital)) {
                return "redirect:/hospitais?sucesso";
            }

        } catch (DataIntegrityViolationException erro) {
            // RESTRIÇÃO DE INTEGRIDADE DO BANCO
        }

        return "redirect:/hospitais?erro";
    }

    // =====================================
    // ABRIR EDIÇÃO
    // =====================================

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model) {

        Hospital hospital = service.buscarPorId(id);

        if (hospital == null) {
            return "redirect:/hospitais?naoEncontrado";
        }

        model.addAttribute("hospital", hospital);

        return "editar-hospital";
    }

    // =====================================
    // SALVAR EDIÇÃO
    // =====================================

    @PostMapping("/atualizar/{id}")
    public String atualizar(
            @PathVariable Long id,
            @ModelAttribute Hospital hospital) {

        try {

            if (service.atualizar(id, hospital)) {
                return "redirect:/hospitais?atualizado";
            }

        } catch (DataIntegrityViolationException erro) {
            // RESTRIÇÃO DO BANCO
        }

        return "redirect:/hospitais/editar/"
                + id + "?erro";
    }

    // =====================================
    // ATIVAR / DESATIVAR
    // =====================================

    @PostMapping("/status")
    public String alterarStatus(
            @RequestParam Long id,
            @RequestParam boolean ativo) {

        if (service.alterarStatus(id, ativo)) {
            return "redirect:/hospitais?statusAtualizado";
        }

        return "redirect:/hospitais?erroStatus";
    }
}
