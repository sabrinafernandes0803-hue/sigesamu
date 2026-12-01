package br.com.sigesamu.controller;


import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import br.com.sigesamu.service.OcorrenciaService;
import br.com.sigesamu.service.DistribuicaoService;
import br.com.sigesamu.model.Ocorrencia;
@Controller
public class BuscaOperacionalController {
    private final OcorrenciaService ocorrencias;
    private final DistribuicaoService distribuicoes;
    public BuscaOperacionalController(OcorrenciaService ocorrencias, DistribuicaoService distribuicoes) { this.ocorrencias=ocorrencias; this.distribuicoes=distribuicoes; }
    public record Linha(Ocorrencia ocorrencia,String status) {}
    @GetMapping("/ocorrencias/busca-operacional")
    public String buscar(@RequestParam(defaultValue="") String local,@RequestParam(defaultValue="") String status,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate data,Model model) {
        Map<Long,String> situacoes=new HashMap<>();
        for(var d:distribuicoes.listarTodas()) situacoes.putIfAbsent(d.getOcorrencia().getId(),d.getEtapa());
        String termo=local.trim().toLowerCase(Locale.ROOT);
        var lista=ocorrencias.listarTodas().stream().map(o->new Linha(o,situacoes.getOrDefault(o.getId(),"PENDENTE")))
            .filter(l->status.isBlank() || status.equals(l.status()))
            .filter(l->data==null || (l.ocorrencia().getDataHora()!=null && data.equals(l.ocorrencia().getDataHora().toLocalDate())))
            .filter(l->termo.isBlank() || (Objects.toString(l.ocorrencia().getEndereco(),"")+" "+Objects.toString(l.ocorrencia().getBairro(),"")+" "+Objects.toString(l.ocorrencia().getCidade(),"")).toLowerCase(Locale.ROOT).contains(termo)).toList();
        model.addAttribute("linhas",lista); model.addAttribute("local",local); model.addAttribute("status",status); model.addAttribute("data",data); return "busca-operacional";
    }
}
