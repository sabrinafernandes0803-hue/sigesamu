
package br.com.sigesamu.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.server.ResponseStatusException;

import br.com.sigesamu.model.Hospital;
import br.com.sigesamu.model.Ocorrencia;
import br.com.sigesamu.model.Paciente;
import br.com.sigesamu.service.OcorrenciaService;
import br.com.sigesamu.service.PacienteService;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;

@Controller
@RequestMapping("/ocorrencias")
public class OcorrenciaController {

    private final OcorrenciaService service;
    private final PacienteService pacienteService;
    private final EntityManager entityManager;

    public OcorrenciaController(
            OcorrenciaService service,
            PacienteService pacienteService,
            EntityManager entityManager) {

        this.service = service;
        this.pacienteService = pacienteService;
        this.entityManager = entityManager;
    }

    // CAMPOS PERMITIDOS NO FORMULARIO

    @InitBinder("ocorrencia")
    public void configurarBinder(WebDataBinder binder) {

        binder.setAllowedFields(
                "solicitante",
                "telefone",
                "dataHora",
                "tipoOcorrencia",
                "descricao"
        );
    }

    // PAGINA PRINCIPAL

    @GetMapping
    public String inicioOcorrencias() {

        return "redirect:/ocorrencias/listar";
    }

    // =====================================
    // US01 - FORMULARIO DE CADASTRO
    // =====================================

    @GetMapping("/nova")
    public String formulario(

            @RequestParam(
                name = "pesquisaPaciente",
                defaultValue = ""
            ) String pesquisaPaciente,

            Model model,
            HttpServletRequest request) {

        verificarPermissaoCadastro(request);

        model.addAttribute(
                "ocorrencia", new Ocorrencia());

        prepararPacientes(
                model,
                pesquisaPaciente,
                null);

        return "ocorrencia";
    }

    // =====================================
    // US01 - SALVAR OCORRENCIA
    // =====================================

    @PostMapping("/salvar")
    public String salvar(

            @ModelAttribute("ocorrencia")
            Ocorrencia ocorrencia,

            BindingResult bindingResult,

            @RequestParam(
                name = "pacienteId",
                required = false
            ) Long pacienteId,

            @RequestParam(
                name = "pesquisaPaciente",
                defaultValue = ""
            ) String pesquisaPaciente,

            Model model,
            HttpServletRequest request) {

        verificarPermissaoCadastro(request);

        if (bindingResult.hasErrors()) {

            model.addAttribute(
                    "erro",
                    "Verifique os dados da ocorrência.");

            prepararPacientes(
                    model,
                    pesquisaPaciente,
                    pacienteId);

            return "ocorrencia";
        }

        try {

            if (pacienteId == null) {

                throw new IllegalArgumentException(
                        "Selecione um paciente ou informe "
                        + "que ainda não foi identificado.");
            }

            // ZERO REPRESENTA PACIENTE NAO IDENTIFICADO

            Long pacienteVinculado =
                    pacienteId == 0L
                        ? null
                        : pacienteId;

            service.salvar(
                    ocorrencia,
                    pacienteVinculado);

            return "redirect:/ocorrencias/nova?sucesso";

        } catch (IllegalArgumentException e) {

            model.addAttribute(
                    "erro",
                    e.getMessage());

            prepararPacientes(
                    model,
                    pesquisaPaciente,
                    pacienteId);

            return "ocorrencia";
        }
    }

    // =====================================
    // US04 - PESQUISA DE PACIENTES
    // =====================================

    private void prepararPacientes(
            Model model,
            String pesquisaPaciente,
            Long pacienteId) {

        List<Paciente> pacientes = new ArrayList<>(
                pacienteService.pesquisar(
                        pesquisaPaciente));

        // PRESERVA A SELECAO EM CASO DE ERRO

        if (pacienteId != null
                && pacienteId > 0
                && pacientes.stream().noneMatch(
                    p -> pacienteId.equals(p.getId()))) {

            pacienteService.buscarPorId(pacienteId)
                    .ifPresent(pacientes::add);
        }

        model.addAttribute(
                "pacientes",
                pacientes);

        model.addAttribute(
                "pesquisaPaciente",
                pesquisaPaciente);

        model.addAttribute(
                "pacienteSelecionado",
                pacienteId);
    }

    // =====================================
    // CONTROLE DE ACESSO AO CADASTRO
    // =====================================

    private void verificarPermissaoCadastro(
            HttpServletRequest request) {

        if (!request.isUserInRole("ADMIN")
                && !request.isUserInRole("ATENDENTE")) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não possui permissão "
                    + "para cadastrar ocorrências.");
        }
    }

    // =====================================
    // US12 - PESQUISA DE OCORRENCIAS
    // =====================================

    @GetMapping("/listar")
    public String listar(

            @RequestParam(
                name = "nome",
                defaultValue = ""
            ) String nome,

            @RequestParam(
                name = "id",
                required = false
            ) Long id,

            @RequestParam(
                name = "tipo",
                defaultValue = ""
            ) String tipo,

            @RequestParam(
                name = "prioridade",
                defaultValue = ""
            ) String prioridade,

            @RequestParam(
                name = "dataInicio",
                required = false
            )
            @DateTimeFormat(
                iso = DateTimeFormat.ISO.DATE
            ) LocalDate dataInicio,

            @RequestParam(
                name = "dataFim",
                required = false
            )
            @DateTimeFormat(
                iso = DateTimeFormat.ISO.DATE
            ) LocalDate dataFim,

            Model model) {

        List<Ocorrencia> todas =
                service.listarTodas();

        String nomeFiltro = nome.trim()
                .toLowerCase(Locale.ROOT);

        String tipoFiltro = tipo.trim();

        String prioridadeFiltro =
                prioridade.trim();

        List<Ocorrencia> filtradas = todas.stream()

                .filter(o -> id == null
                        || id.equals(o.getId()))

                .filter(o -> {

                    if (nomeFiltro.isEmpty()) {
                        return true;
                    }

                    String solicitante =
                            o.getSolicitante();

                    return solicitante != null
                            && solicitante
                                .toLowerCase(Locale.ROOT)
                                .contains(nomeFiltro);
                })

                .filter(o -> tipoFiltro.isEmpty()
                        || tipoFiltro.equalsIgnoreCase(
                                o.getTipoOcorrencia()))

                .filter(o -> prioridadeFiltro.isEmpty()
                        || prioridadeFiltro.equalsIgnoreCase(
                                o.getPrioridade()))

                .filter(o -> {

                    if (dataInicio == null) {
                        return true;
                    }

                    LocalDateTime data =
                            o.getDataHora();

                    return data != null
                            && !data.toLocalDate()
                                .isBefore(dataInicio);
                })

                .filter(o -> {

                    if (dataFim == null) {
                        return true;
                    }

                    LocalDateTime data =
                            o.getDataHora();

                    return data != null
                            && !data.toLocalDate()
                                .isAfter(dataFim);
                })

                .toList();

        model.addAttribute(
                "ocorrencias", filtradas);

        model.addAttribute(
                "nomePesquisado", nome);

        model.addAttribute(
                "idPesquisado", id);

        model.addAttribute(
                "tipoSelecionado", tipo);

        model.addAttribute(
                "prioridadeSelecionada", prioridade);

        model.addAttribute(
                "dataInicio", dataInicio);

        model.addAttribute(
                "dataFim", dataFim);

        return "listar-ocorrencias";
    }

    // =====================================
    // EDITAR OCORRENCIA
    // =====================================

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model) {

        return service.buscarPorId(id)

                .map(ocorrencia -> {

                    model.addAttribute(
                            "ocorrencia",
                            ocorrencia);

                    return "editar-ocorrencia";
                })

                .orElse(
                    "redirect:/ocorrencias/listar?naoEncontrada"
                );
    }

    @PostMapping("/atualizar/{id}")
    public String atualizar(

            @PathVariable Long id,

            @ModelAttribute
            Ocorrencia ocorrencia) {

        boolean atualizada =
                service.atualizar(id, ocorrencia);

        if (!atualizada) {

            return "redirect:/ocorrencias/listar?naoEncontrada";
        }

        return "redirect:/ocorrencias/listar?atualizada";
    }

    // =====================================
    // US02 - CLASSIFICACAO
    // =====================================

    @GetMapping("/classificacao")
    public String paginaClassificacao(Model model) {

        model.addAttribute(
                "ocorrencias",
                service.listarTodas());

        return "classificacao-ocorrencia";
    }

    @GetMapping("/classificacao/{id}")
    public String formularioClassificacao(
            @PathVariable Long id,
            Model model) {

        return service.buscarPorId(id)

                .map(ocorrencia -> {

                    model.addAttribute(
                            "ocorrencia",
                            ocorrencia);

                    return "classificar-ocorrencia";
                })

                .orElse(
                    "redirect:/ocorrencias/classificacao?naoEncontrada"
                );
    }

    @PostMapping("/classificar/{id}")
    public String salvarClassificacao(

            @PathVariable Long id,

            @RequestParam("prioridade")
            String prioridade,

            @RequestParam(
                name = "observacaoClassificacao",
                required = false
            ) String observacao) {

        boolean classificada =
                service.classificar(
                        id,
                        prioridade,
                        observacao);

        if (!classificada) {

            return "redirect:/ocorrencias/classificacao?erro";
        }

        return "redirect:/ocorrencias/classificacao?sucesso";
    }

    // =====================================
    // US03 - LOCALIZACAO
    // =====================================

    @GetMapping("/localizacao")
    public String paginaLocalizacao(Model model) {

        model.addAttribute(
                "ocorrencias",
                service.listarTodas());

        return "localizacao-ocorrencia";
    }

    @GetMapping("/localizacao/{id}")
    public String formularioLocalizacao(
            @PathVariable Long id,
            Model model) {

        return service.buscarPorId(id)

                .map(ocorrencia -> {

                    model.addAttribute(
                            "ocorrencia",
                            ocorrencia);

                    return "editar-localizacao";
                })

                .orElse(
                    "redirect:/ocorrencias/localizacao?naoEncontrada"
                );
    }

    @PostMapping("/localizacao/salvar/{id}")
    public String salvarLocalizacao(

            @PathVariable Long id,

            @RequestParam("endereco")
            String endereco,

            @RequestParam(
                name = "numero",
                required = false
            ) String numero,

            @RequestParam("bairro")
            String bairro,

            @RequestParam("cidade")
            String cidade,

            @RequestParam("estado")
            String estado,

            @RequestParam(
                name = "cep",
                required = false
            ) String cep,

            @RequestParam(
                name = "pontoReferencia",
                required = false
            ) String pontoReferencia) {

        boolean salva =
                service.salvarLocalizacao(
                    id,
                    endereco,
                    numero,
                    bairro,
                    cidade,
                    estado,
                    cep,
                    pontoReferencia);

        if (!salva) {

            return "redirect:/ocorrencias/localizacao/"
                    + id + "?erro";
        }

        return "redirect:/ocorrencias/localizacao?sucesso";
    }

    // =====================================
    // US17 - ENCAMINHAMENTO
    // =====================================

    @GetMapping("/encaminhar/{id}")
    @Transactional
    public String formularioEncaminhamento(
            @PathVariable Long id,
            Model model) {

        Ocorrencia ocorrencia =
                entityManager.find(
                        Ocorrencia.class,
                        id);

        if (ocorrencia == null) {

            return "redirect:/ocorrencias/listar?naoEncontrada";
        }

        List<Hospital> hospitais =
                entityManager.createQuery(

                    "SELECT h FROM Hospital h "
                    + "WHERE h.ativo = true "
                    + "ORDER BY h.nome",

                    Hospital.class

                ).getResultList();

        model.addAttribute(
                "ocorrencia", ocorrencia);

        model.addAttribute(
                "hospitais", hospitais);

        return "encaminhar-ocorrencia";
    }

    @PostMapping("/encaminhar/{id}")
    @Transactional
    public String salvarEncaminhamento(

            @PathVariable Long id,

            @RequestParam("hospitalId")
            Long hospitalId) {

        Ocorrencia ocorrencia =
                entityManager.find(
                        Ocorrencia.class,
                        id);

        if (ocorrencia == null) {

            return "redirect:/ocorrencias/listar?naoEncontrada";
        }

        Hospital hospital =
                entityManager.find(
                        Hospital.class,
                        hospitalId);

        if (hospital == null
                || !hospital.isAtivo()) {

            return "redirect:/ocorrencias/encaminhar/"
                    + id + "?hospitalInvalido";
        }

        ocorrencia.setHospitalDestino(hospital);

        return "redirect:/ocorrencias/encaminhar/"
                + id + "?sucesso";
    }
}
