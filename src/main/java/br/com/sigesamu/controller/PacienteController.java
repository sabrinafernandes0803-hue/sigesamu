
package br.com.sigesamu.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.com.sigesamu.model.Ocorrencia;
import br.com.sigesamu.model.Paciente;
import br.com.sigesamu.service.OcorrenciaService;
import br.com.sigesamu.service.PacienteService;

@Controller
@RequestMapping("/pacientes")
public class PacienteController {

    private final PacienteService pacienteService;
    private final OcorrenciaService ocorrenciaService;

    public PacienteController(
            PacienteService pacienteService,
            OcorrenciaService ocorrenciaService) {

        this.pacienteService = pacienteService;
        this.ocorrenciaService = ocorrenciaService;
    }

    // CAMPOS PERMITIDOS NO FORMULARIO

    @InitBinder("paciente")
    public void configurarBinder(WebDataBinder binder) {

        binder.setAllowedFields(
                "id",
                "nome",
                "cpf",
                "sus",
                "dataNascimento",
                "sexo",
                "telefone",
                "alergias",
                "observacoes"
        );
    }

    // LISTAR E PESQUISAR PACIENTES

    @GetMapping
    public String listar(
            @RequestParam(
                name = "pesquisa",
                required = false,
                defaultValue = ""
            ) String pesquisa,
            Model model) {

        model.addAttribute(
                "pacientes",
                pacienteService.pesquisar(pesquisa)
        );

        model.addAttribute("pesquisa", pesquisa);

        return "lista-pacientes";
    }

    // NOVO PACIENTE

    @GetMapping("/novo")
    public String novo(Model model) {

        Paciente paciente = new Paciente();

        model.addAttribute("paciente", paciente);

        prepararFormulario(model, paciente);

        return "paciente";
    }

    // EDITAR PACIENTE EXISTENTE

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Paciente> resultado =
                pacienteService.buscarPorId(id);

        if (resultado.isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    "Paciente não encontrado."
            );

            return "redirect:/pacientes";
        }

        Paciente paciente = resultado.get();

        model.addAttribute("paciente", paciente);

        prepararFormulario(model, paciente);

        return "paciente";
    }

    // SALVAR PACIENTE

    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute("paciente") Paciente paciente,
            BindingResult bindingResult,

            @RequestParam(
                name = "ocorrenciaId",
                required = false
            ) Long ocorrenciaId,

            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {

            model.addAttribute(
                    "erro",
                    "Verifique os dados informados no formulário."
            );

            prepararFormulario(model, paciente);

            model.addAttribute(
                    "ocorrenciaSelecionada",
                    ocorrenciaId
            );

            return "paciente";
        }

        try {

            boolean novoPaciente = paciente.getId() == null;

            pacienteService.salvar(
                    paciente,
                    ocorrenciaId
            );

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    novoPaciente
                        ? "Paciente cadastrado com sucesso!"
                        : "Paciente atualizado com sucesso!"
            );

            return "redirect:/pacientes";

        } catch (IllegalArgumentException e) {

            model.addAttribute("erro", e.getMessage());

            prepararFormulario(model, paciente);

            model.addAttribute(
                    "ocorrenciaSelecionada",
                    ocorrenciaId
            );

            return "paciente";
        }
    }

    // PREPARAR DADOS DO FORMULARIO

    private void prepararFormulario(
            Model model,
            Paciente paciente) {

        model.addAttribute(
                "ocorrencias",
                ocorrenciaService.listarTodas()
        );

        List<Long> ocorrenciasVinculadas =
                pacienteService.buscarPorId(paciente.getId())
                        .map(p -> p.getOcorrencias()
                                .stream()
                                .map(Ocorrencia::getId)
                                .toList())
                        .orElse(List.of());

        model.addAttribute(
                "ocorrenciasVinculadas",
                ocorrenciasVinculadas
        );
    }
}
