package br.com.sigesamu.controller;


import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import br.com.sigesamu.repository.OcorrenciaRepository;
import br.com.sigesamu.repository.HospitalRepository;
@Controller
@RequestMapping("/ocorrencias/recomendacao")
public class RecomendacaoHospitalController {
    private final OcorrenciaRepository ocorrencias;
    private final HospitalRepository hospitais;
    public RecomendacaoHospitalController(OcorrenciaRepository ocorrencias, HospitalRepository hospitais) { this.ocorrencias=ocorrencias; this.hospitais=hospitais; }
    public record Opcao(Long id, String nome, String cidade, String tipo, Double distancia) {}
    @GetMapping("/{id}")
    @Transactional(readOnly=true)
    public String pagina(@PathVariable Long id, Model model) {
        var o=ocorrencias.findById(id).orElse(null);
        if(o==null) return "redirect:/ocorrencias/listar";
        List<Opcao> opcoes=new ArrayList<>();
        for(var h:hospitais.findAll()) if(h.isAtivo()) {
            Double km=null;
            if(valido(o.getLatitude(),o.getLongitude()) && valido(h.getLatitude(),h.getLongitude())) km=distancia(o.getLatitude(),o.getLongitude(),h.getLatitude(),h.getLongitude());
            opcoes.add(new Opcao(h.getId(),h.getNome(),h.getCidade(),h.getTipoAtendimento(),km));
        }
        opcoes.sort(Comparator.comparing(Opcao::distancia,Comparator.nullsLast(Comparator.naturalOrder())));
        model.addAttribute("ocorrencia",o); model.addAttribute("opcoes",opcoes); return "recomendacao-hospital";
    }
    @PostMapping("/{id}") @Transactional
    public String coordenadas(@PathVariable Long id,@RequestParam Double latitude,@RequestParam Double longitude) {
        var o=ocorrencias.buscarComBloqueio(id).orElse(null);
        if(o==null) return "redirect:/ocorrencias/listar";
        if(!valido(latitude,longitude)) return "redirect:/ocorrencias/recomendacao/"+id+"?erro";
        o.setLatitude(latitude); o.setLongitude(longitude); return "redirect:/ocorrencias/recomendacao/"+id;
    }
    private boolean valido(Double a,Double b) { return a!=null && b!=null && Double.isFinite(a) && Double.isFinite(b) && Math.abs(a)<=90 && Math.abs(b)<=180; }
    private double distancia(double a,double b,double c,double d) {
        double x=Math.toRadians(c-a), y=Math.toRadians(d-b);
        double z=Math.pow(Math.sin(x/2),2)+Math.cos(Math.toRadians(a))*Math.cos(Math.toRadians(c))*Math.pow(Math.sin(y/2),2);
        return 6371*2*Math.asin(Math.sqrt(Math.max(0,Math.min(1,z))));
    }
}
