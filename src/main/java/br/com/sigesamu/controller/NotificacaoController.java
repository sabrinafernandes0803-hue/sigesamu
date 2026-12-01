
package br.com.sigesamu.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import br.com.sigesamu.model.Ambulancia;
import br.com.sigesamu.model.Equipe;
import br.com.sigesamu.model.Ocorrencia;
import br.com.sigesamu.service.AmbulanciaService;
import br.com.sigesamu.service.EquipeService;
import br.com.sigesamu.service.NotificacaoOcorrenciaService;
import br.com.sigesamu.service.OcorrenciaService;

@Controller
public class NotificacaoController {

    private final OcorrenciaService ocorrenciaService;
    private final AmbulanciaService ambulanciaService;
    private final EquipeService equipeService;
    private final NotificacaoOcorrenciaService notificacaoService;

    public NotificacaoController(
            OcorrenciaService ocorrenciaService,
            AmbulanciaService ambulanciaService,
            EquipeService equipeService,
            NotificacaoOcorrenciaService notificacaoService) {

        this.ocorrenciaService = ocorrenciaService;
        this.ambulanciaService = ambulanciaService;
        this.equipeService = equipeService;
        this.notificacaoService = notificacaoService;
    }

    // =====================================
    // CENTRAL DE NOTIFICAÇÕES
    // =====================================

    @GetMapping("/notificacoes")
    public String notificacoes(Model model) {

        // CLASSIFICAÇÕES PENDENTES
        List<Ocorrencia> pendentes =
                ocorrenciaService.listarTodas()
                    .stream()
                    .filter(o ->
                            o.getPrioridade() == null ||
                            o.getPrioridade().isBlank()
                    )
                    .toList();

        // AMBULÂNCIAS OCUPADAS
        List<Ambulancia> ambulanciasOcupadas =
                ambulanciaService.listarTodas()
                    .stream()
                    .filter(a ->
                            "EM_ATENDIMENTO".equals(
                                    a.getStatus()
                            )
                    )
                    .toList();

        // EQUIPES OCUPADAS
        List<Equipe> equipesOcupadas =
                equipeService.listarTodas()
                    .stream()
                    .filter(e ->
                            "EM_ATENDIMENTO".equals(
                                    e.getStatus()
                            )
                    )
                    .toList();

        // DADOS EXISTENTES DA CENTRAL
        model.addAttribute("pendentes", pendentes);

        model.addAttribute(
                "ambulanciasOcupadas",
                ambulanciasOcupadas
        );

        model.addAttribute(
                "equipesOcupadas",
                equipesOcupadas
        );

        model.addAttribute(
                "totalPendentes",
                pendentes.size()
        );

        model.addAttribute(
                "totalAmbulanciasOcupadas",
                ambulanciasOcupadas.size()
        );

        model.addAttribute(
                "totalEquipesOcupadas",
                equipesOcupadas.size()
        );

        // =====================================
        // US18 - NOVAS OCORRÊNCIAS
        // =====================================

        model.addAttribute(
                "notificacoesNovas",
                notificacaoService.listarNaoLidas()
        );

        model.addAttribute(
                "totalNotificacoesNovas",
                notificacaoService.contarNaoLidas()
        );

        return "notificacoes";
    }

    // =====================================
    // MARCAR NOTIFICAÇÃO COMO LIDA
    // =====================================

    @PostMapping("/notificacoes/ler/{id}")
    public String marcarComoLida(@PathVariable Long id) {

        boolean marcada =
                notificacaoService.marcarComoLida(id);

        if (!marcada) {
            return "redirect:/notificacoes?erroLeitura";
        }

        return "redirect:/notificacoes?notificacaoLida";
    }
}
