
package br.com.sigesamu.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import br.com.sigesamu.model.Hospital;
import br.com.sigesamu.repository.HospitalRepository;

@Component
public class HospitalDataInitializer implements CommandLineRunner {

    private final HospitalRepository repository;

    public HospitalDataInitializer(
            HospitalRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {

        // ITAPETININGA
        inserir(
            "Hospital Dr. Léo Orsi Bernardes",
            "Itapetininga",
            "Rua Padre Albuquerque, 245 - Centro",
            "(15) 3275-7800",
            "SUS"
        );

        inserir(
            "Hospital Unimed Sul Paulista Dr. José Silva Dantas Filho",
            "Itapetininga",
            "Avenida Wenceslau Braz, 2700 - Vila Popular",
            "(15) 3376-9800",
            "CONVENIO/PARTICULAR"
        );

        // SÃO MIGUEL ARCANJO
        inserir(
            "Hospital São Miguel Arcanjo",
            "São Miguel Arcanjo",
            "Rua Tadashi Takenaka, 100 - Centro",
            "(15) 3279-8300",
            "SUS"
        );

        // ANGATUBA
        inserir(
            "Hospital Angatuba",
            "Angatuba",
            "Praça Levy Lisboa, 1202 - Centro",
            "(15) 3255-1055",
            "SUS"
        );

        // CAPÃO BONITO
        inserir(
            "Santa Casa de Misericórdia de Capão Bonito",
            "Capão Bonito",
            "Rua Auta de Camargo Lírio, 51 - Centro",
            "(15) 3543-9600",
            "SUS/CONVENIO"
        );

        // TATUÍ
        inserir(
            "Santa Casa de Misericórdia de Tatuí",
            "Tatuí",
            "Rua Maneco Pereira, 299 - Centro",
            "(15) 3305-8200",
            "SUS"
        );

        // CERQUILHO
        inserir(
            "Santa Casa de Misericórdia de Cerquilho",
            "Cerquilho",
            "Rua Sete de Setembro, 641 - Recanto do Sol",
            "(15) 3384-8444",
            "SUS"
        );
    }

    // =====================================
    // INSERIR SOMENTE SE NÃO EXISTIR
    // =====================================

    private void inserir(
            String nome,
            String cidade,
            String endereco,
            String telefone,
            String tipo) {

        boolean existe =
                repository.existsByNomeIgnoreCaseAndCidadeIgnoreCase(
                        nome,
                        cidade
                );

        if (existe) {
            return;
        }

        Hospital hospital = new Hospital();

        hospital.setNome(nome);
        hospital.setCidade(cidade);
        hospital.setEstado("SP");
        hospital.setEndereco(endereco);
        hospital.setTelefone(telefone);
        hospital.setTipoAtendimento(tipo);
        hospital.setAtivo(true);

        repository.save(hospital);
    }
}
