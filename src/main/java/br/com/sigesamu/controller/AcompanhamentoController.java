
package br.com.sigesamu.controller;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.com.sigesamu.model.Distribuicao;
import br.com.sigesamu.service.DistribuicaoService;

@Controller
@RequestMapping("/ocorrencias/acompanhamento")
public class AcompanhamentoController {

    private final DistribuicaoService distribuicaoService;

    public AcompanhamentoController(
            DistribuicaoService distribuicaoService) {

        this.distribuicaoService = distribuicaoService;
    }

    @GetMapping
    public String acompanhar(

            @RequestParam(
                name = "pesquisa",
                required = false,
                defaultValue = ""
            ) String pesquisa,

            @RequestParam(
                name = "status",
                required = false,
                defaultValue = ""
            ) String status,

            @RequestParam(
                name = "prioridade",
                required = false,
                defaultValue = ""
            ) String prioridade,

            Model model) {

        // BUSCA TODAS AS DISTRIBUICOES

        List<Distribuicao> todas =
                distribuicaoService.listarTodas();

        // INDICADORES GERAIS

        long total = todas.size();

        long emAtendimento = todas.stream()
                .filter(d -> "EM_ATENDIMENTO".equals(
                        d.getStatus()))
                .count();

        long finalizados = todas.stream()
                .filter(d -> "FINALIZADO".equals(
                        d.getStatus()))
                .count();

        // PREPARA OS FILTROS

        String textoPesquisa = pesquisa.trim()
                .toLowerCase(Locale.ROOT);

        String statusFiltro = status.trim();

        String prioridadeFiltro = prioridade.trim();

        // FILTRA OS ATENDIMENTOS

        List<Distribuicao> filtradas = todas.stream()

                .filter(d -> {

                    if (textoPesquisa.isEmpty()) {
                        return true;
                    }

                    String nome = d.getOcorrencia()
                            .getSolicitante()
                            .toLowerCase(Locale.ROOT);

                    String numero = String.valueOf(
                            d.getOcorrencia().getId());

                    return nome.contains(textoPesquisa)
                            || numero.equals(textoPesquisa);
                })

                .filter(d -> {

                    if (statusFiltro.isEmpty()) {
                        return true;
                    }

                    return statusFiltro.equals(
                            d.getStatus());
                })

                .filter(d -> {

                    if (prioridadeFiltro.isEmpty()) {
                        return true;
                    }

                    return prioridadeFiltro.equalsIgnoreCase(
                            d.getOcorrencia().getPrioridade());
                })

                .toList();

        // ENVIA OS DADOS PARA O HTML

        model.addAttribute("distribuicoes", filtradas);

        model.addAttribute("total", total);
        model.addAttribute("emAtendimento", emAtendimento);
        model.addAttribute("finalizados", finalizados);

        model.addAttribute("totalFiltrado", filtradas.size());

        // MANTEM OS FILTROS SELECIONADOS

        model.addAttribute("pesquisa", pesquisa);
        model.addAttribute("statusSelecionado", status);
        model.addAttribute("prioridadeSelecionada", prioridade);

        return "acompanhamento-atendimento";
    }

    @org.springframework.web.bind.annotation.PostMapping("/avancar")
    public String avancar(@RequestParam Long distribuicaoId) {
        return "redirect:/ocorrencias/acompanhamento?" + (distribuicaoService.avancarEtapa(distribuicaoId) ? "etapaAtualizada" : "erroEtapa");
    }
}
