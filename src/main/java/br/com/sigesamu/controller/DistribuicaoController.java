
package br.com.sigesamu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.sigesamu.service.AmbulanciaService;
import br.com.sigesamu.service.DistribuicaoService;
import br.com.sigesamu.service.EquipeService;
import br.com.sigesamu.service.OcorrenciaService;

@Controller
@RequestMapping("/ocorrencias/distribuicao")
public class DistribuicaoController {

    private final DistribuicaoService distribuicaoService;
    private final OcorrenciaService ocorrenciaService;
    private final EquipeService equipeService;
    private final AmbulanciaService ambulanciaService;

    // =====================================
    // CONSTRUTOR
    // =====================================

    public DistribuicaoController(
            DistribuicaoService distribuicaoService,
            OcorrenciaService ocorrenciaService,
            EquipeService equipeService,
            AmbulanciaService ambulanciaService) {

        this.distribuicaoService = distribuicaoService;
        this.ocorrenciaService = ocorrenciaService;
        this.equipeService = equipeService;
        this.ambulanciaService = ambulanciaService;
    }

    // =====================================
    // EXIBIR PAGINA DE DISTRIBUICAO
    // =====================================

    @GetMapping
    public String paginaDistribuicao(Model model) {
        var idsDistribuidos = distribuicaoService.listarTodas().stream()
                .map(d -> d.getOcorrencia().getId()).collect(java.util.stream.Collectors.toSet());

        model.addAttribute(
                "ocorrencias",
                ocorrenciaService.listarTodas().stream()
                    .filter(o -> o.getPrioridade() != null && !o.getPrioridade().isBlank()
                        && o.getEndereco() != null && !o.getEndereco().isBlank()
                        && o.getCidade() != null && !o.getCidade().isBlank())
                    .filter(o -> !idsDistribuidos.contains(o.getId())).toList()
        );

        model.addAttribute(
                "equipes",
                equipeService.listarDisponiveis()
        );

        model.addAttribute(
                "ambulancias",
                ambulanciaService.listarDisponiveis()
        );

        model.addAttribute(
                "distribuicoes",
                distribuicaoService.listarTodas()
        );

        return "distribuicao-ocorrencias";
    }

    // =====================================
    // SALVAR DISTRIBUICAO
    // =====================================

    @PostMapping("/salvar")
    public String salvarDistribuicao(
            @RequestParam("ocorrenciaId") Long ocorrenciaId,
            @RequestParam("equipeId") Long equipeId,
            @RequestParam("ambulanciaId") Long ambulanciaId) {

        boolean distribuida = distribuicaoService.distribuir(
                ocorrenciaId,
                equipeId,
                ambulanciaId
        );

        if (!distribuida) {
            return "redirect:/ocorrencias/distribuicao?erro";
        }

        return "redirect:/ocorrencias/distribuicao?sucesso";
    }

    // =====================================
    // FINALIZAR ATENDIMENTO
    // =====================================

    @PostMapping("/finalizar")
    public String finalizarAtendimento(
            @RequestParam("distribuicaoId") Long distribuicaoId) {

        boolean finalizada =
                distribuicaoService.finalizar(distribuicaoId);

        if (!finalizada) {
            return "redirect:/ocorrencias/distribuicao?erroFinalizar";
        }

        return "redirect:/ocorrencias/distribuicao?finalizada";
    }
}
