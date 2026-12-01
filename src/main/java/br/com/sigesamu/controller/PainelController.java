
package br.com.sigesamu.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import br.com.sigesamu.model.Ambulancia;
import br.com.sigesamu.model.Equipe;
import br.com.sigesamu.model.Ocorrencia;
import br.com.sigesamu.service.AmbulanciaService;
import br.com.sigesamu.service.EquipeService;
import br.com.sigesamu.service.OcorrenciaService;

@Controller
public class PainelController {

    private final OcorrenciaService ocorrenciaService;
    private final AmbulanciaService ambulanciaService;
    private final EquipeService equipeService;
    private final br.com.sigesamu.service.DistribuicaoService distribuicaoService;

    // CONSTRUTOR
    public PainelController(
            OcorrenciaService ocorrenciaService,
            AmbulanciaService ambulanciaService,
            EquipeService equipeService, br.com.sigesamu.service.DistribuicaoService distribuicaoService) {

        this.ocorrenciaService = ocorrenciaService;
        this.ambulanciaService = ambulanciaService;
        this.equipeService = equipeService;
        this.distribuicaoService = distribuicaoService;
    }

    // =====================================
    // PAINEL PRINCIPAL DO SIGESAMU
    // =====================================

    @GetMapping("/painel")
    public String painel(Model model) {

        // =====================================
        // OCORRÊNCIAS
        // =====================================

        List<Ocorrencia> ocorrencias =
                ocorrenciaService.listarTodas();

        int totalOcorrencias = ocorrencias.size();

        long classificacoesPendentes = ocorrencias.stream()
                .filter(ocorrencia ->
                        ocorrencia.getPrioridade() == null
                        || ocorrencia.getPrioridade().isBlank()
                )
                .count();

        // =====================================
        // AMBULÂNCIAS
        // =====================================

        List<Ambulancia> ambulancias =
                ambulanciaService.listarTodas();

        long ambulanciasDisponiveis = ambulancias.stream()
                .filter(ambulancia ->
                        "DISPONIVEL".equals(ambulancia.getStatus())
                )
                .count();

        long ambulanciasEmAtendimento = ambulancias.stream()
                .filter(ambulancia ->
                        "EM_ATENDIMENTO".equals(ambulancia.getStatus())
                )
                .count();

        // =====================================
        // EQUIPES
        // =====================================

        List<Equipe> equipes =
                equipeService.listarTodas();

        long equipesDisponiveis = equipes.stream()
                .filter(equipe ->
                        "DISPONIVEL".equals(equipe.getStatus())
                )
                .count();

        long equipesEmAtendimento = equipes.stream()
                .filter(equipe ->
                        "EM_ATENDIMENTO".equals(equipe.getStatus())
                )
                .count();

        // =====================================
        // ENVIAR INDICADORES PARA O HTML
        // =====================================

        model.addAttribute(
                "totalOcorrencias",
                totalOcorrencias
        );

        model.addAttribute(
                "classificacoesPendentes",
                classificacoesPendentes
        );

        model.addAttribute(
                "ambulanciasDisponiveis",
                ambulanciasDisponiveis
        );

        model.addAttribute(
                "ambulanciasEmAtendimento",
                ambulanciasEmAtendimento
        );

        model.addAttribute(
                "equipesDisponiveis",
                equipesDisponiveis
        );

        model.addAttribute(
                "equipesEmAtendimento",
                equipesEmAtendimento
        );

        var distribuicoes = distribuicaoService.listarTodas();
        model.addAttribute("atendimentosFinalizados", distribuicoes.stream().filter(d -> "FINALIZADO".equals(d.getStatus())).count());
        model.addAttribute("atendimentosAtivos", distribuicoes.stream().filter(d -> "EM_ATENDIMENTO".equals(d.getStatus())).count());
        return "painel";
    }
}
