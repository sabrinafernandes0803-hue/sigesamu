
package br.com.sigesamu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.sigesamu.service.EncaminhamentoService;
import br.com.sigesamu.service.HospitalService;
import br.com.sigesamu.service.OcorrenciaService;
import br.com.sigesamu.service.PacienteService;

@Controller
@RequestMapping("/encaminhamentos")
public class EncaminhamentoController {

    private final EncaminhamentoService service;
    private final PacienteService pacienteService;
    private final OcorrenciaService ocorrenciaService;
    private final HospitalService hospitalService;

    public EncaminhamentoController(
            EncaminhamentoService service,
            PacienteService pacienteService,
            OcorrenciaService ocorrenciaService,
            HospitalService hospitalService) {

        this.service = service;
        this.pacienteService = pacienteService;
        this.ocorrenciaService = ocorrenciaService;
        this.hospitalService = hospitalService;
    }

    // =====================================
    // FORMULÁRIO E HISTÓRICO
    // =====================================

    @GetMapping
    public String pagina(Model model) {

        model.addAttribute(
                "pacientes",
                pacienteService.listarTodos()
        );

        model.addAttribute(
                "ocorrencias",
                ocorrenciaService.listarTodas()
        );

        model.addAttribute(
                "hospitais",
                hospitalService.listarAtivos()
        );

        model.addAttribute(
                "encaminhamentos",
                service.listarTodos()
        );

        return "encaminhamentos";
    }

    // =====================================
    // SALVAR ENCAMINHAMENTO
    // =====================================

    @PostMapping("/salvar")
    public String salvar(
            @RequestParam Long pacienteId,
            @RequestParam Long ocorrenciaId,
            @RequestParam Long hospitalId,

            @RequestParam(
                name = "observacoes",
                required = false
            )
            String observacoes) {

        boolean salvo = service.registrar(
                pacienteId,
                ocorrenciaId,
                hospitalId,
                observacoes
        );

        if (salvo) {
            return "redirect:/encaminhamentos?sucesso";
        }

        return "redirect:/encaminhamentos?erro";
    }
}
