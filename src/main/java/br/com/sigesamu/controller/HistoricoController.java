
package br.com.sigesamu.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
@RequestMapping("/ocorrencias/historico")
public class HistoricoController {

    private final DistribuicaoService distribuicaoService;

    public HistoricoController(
            DistribuicaoService distribuicaoService) {
        this.distribuicaoService = distribuicaoService;
    }

    // EXIBIR HISTÓRICO E APLICAR FILTROS
    @GetMapping
    public String historico(

            @RequestParam(defaultValue = "")
            String pesquisa,

            @RequestParam(defaultValue = "")
            String status,

            @RequestParam(required = false)
            LocalDate dataInicio,

            @RequestParam(required = false)
            LocalDate dataFim,

            Model model) {

        // CONSULTA AS DISTRIBUIÇÕES EXISTENTES
        List<Distribuicao> todas =
                distribuicaoService.listarTodas();

        String textoPesquisa = pesquisa.trim()
                .toLowerCase(Locale.ROOT);

        String statusFiltro = status.trim();

        // FILTRA SEM MODIFICAR O BANCO
        List<Distribuicao> filtradas = todas.stream()

                // PESQUISA POR ID OU SOLICITANTE
                .filter(d -> {

                    if (textoPesquisa.isEmpty()) {
                        return true;
                    }

                    String numero = String.valueOf(
                            d.getOcorrencia().getId());

                    String solicitante =
                            d.getOcorrencia().getSolicitante();

                    String nome = solicitante == null
                            ? ""
                            : solicitante.toLowerCase(Locale.ROOT);

                    return numero.equals(textoPesquisa)
                            || nome.contains(textoPesquisa);
                })

                // FILTRO POR STATUS
                .filter(d -> statusFiltro.isEmpty()
                        || statusFiltro.equals(d.getStatus()))

                // FILTRO POR DATA INICIAL
                .filter(d -> {

                    if (dataInicio == null) {
                        return true;
                    }

                    LocalDateTime data =
                            d.getDataDistribuicao();

                    return data != null &&
                            !data.toLocalDate()
                                    .isBefore(dataInicio);
                })

                // FILTRO POR DATA FINAL
                .filter(d -> {

                    if (dataFim == null) {
                        return true;
                    }

                    LocalDateTime data =
                            d.getDataDistribuicao();

                    return data != null &&
                            !data.toLocalDate()
                                    .isAfter(dataFim);
                })

                .toList();

        // INDICADORES GERAIS
        long total = todas.size();

        long finalizados = todas.stream()
                .filter(d -> "FINALIZADO".equals(
                        d.getStatus()))
                .count();

        long emAtendimento = todas.stream()
                .filter(d -> "EM_ATENDIMENTO".equals(
                        d.getStatus()))
                .count();

        // ENVIA OS DADOS PARA A PÁGINA
        model.addAttribute("distribuicoes", filtradas);

        model.addAttribute("total", total);
        model.addAttribute("finalizados", finalizados);
        model.addAttribute("emAtendimento", emAtendimento);
        model.addAttribute("totalFiltrado", filtradas.size());

        // MANTÉM OS FILTROS SELECIONADOS
        model.addAttribute("pesquisa", pesquisa);
        model.addAttribute("statusSelecionado", status);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);

        return "historico-atendimentos";
    }
}
