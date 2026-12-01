
package br.com.sigesamu.config;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import br.com.sigesamu.model.Usuario;
import br.com.sigesamu.repository.UsuarioRepository;

@Configuration
public class SecurityConfig {

    // =====================================
    // CONFIGURAÇÃO DE SEGURANÇA
    // =====================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                // PÁGINAS PÚBLICAS
                .requestMatchers(
                    "/",
                    "/login",
                    "/css/**",
                    "/img/**",
                    "/js/**",
                    "/favicon.ico"
                ).permitAll()

                // CONSULTAS OPERACIONAIS
                .requestMatchers(HttpMethod.GET, "/ambulancias", "/equipes").hasAnyRole("ADMIN", "OPERADOR")
                .requestMatchers("/ocorrencias/nova", "/ocorrencias/salvar", "/ocorrencias/editar/**", "/ocorrencias/atualizar/**", "/ocorrencias/classificacao/**", "/ocorrencias/classificar/**", "/ocorrencias/localizacao/**").hasAnyRole("ADMIN", "ATENDENTE")
                .requestMatchers("/ocorrencias/acompanhamento/**", "/notificacoes/**", "/encaminhamentos/**", "/ocorrencias/recomendacao/**").hasAnyRole("ADMIN", "OPERADOR")
                .requestMatchers("/ocorrencias/historico/**", "/hospitais", "/hospitais/**").hasRole("ADMIN")

                // GERENCIAMENTO DE USUÁRIOS
                // SOMENTE ADMINISTRADOR
                .requestMatchers(
                    "/usuarios",
                    "/usuarios/**"
                ).hasRole("ADMIN")

                // EQUIPES
                // SOMENTE ADMINISTRADOR
                .requestMatchers(
                    "/equipes",
                    "/equipes/**"
                ).hasRole("ADMIN")

                // AMBULÂNCIAS
                // SOMENTE ADMINISTRADOR
                .requestMatchers(
                    "/ambulancias",
                    "/ambulancias/**"
                ).hasRole("ADMIN")

                // DISTRIBUIÇÃO
                // ADMINISTRADOR E OPERADOR
                .requestMatchers(
                    "/ocorrencias/distribuicao",
                    "/ocorrencias/distribuicao/**"
                ).hasAnyRole("ADMIN", "OPERADOR")

                // PACIENTES
                // ADMINISTRADOR E ATENDENTE
                .requestMatchers(
                    "/pacientes",
                    "/pacientes/**"
                ).hasAnyRole("ADMIN", "ATENDENTE")

                // HOSPITAIS
                // SOMENTE ADMIN ALTERA
                .requestMatchers(
                    HttpMethod.POST,
                    "/hospitais/**"
                ).hasRole("ADMIN")

                // EDIÇÃO DE HOSPITAIS
                .requestMatchers(
                    "/hospitais/editar/**"
                ).hasRole("ADMIN")

                // ENCAMINHAMENTOS
                // SOMENTE ADMIN E OPERADOR ALTERAM
                .requestMatchers(
                    HttpMethod.POST,
                    "/encaminhamentos/**",
                    "/ocorrencias/encaminhar/**"
                ).hasAnyRole("ADMIN", "OPERADOR")

                // ABRIR FORMULÁRIO DE ENCAMINHAMENTO
                .requestMatchers(
                    "/ocorrencias/encaminhar/**"
                ).hasAnyRole("ADMIN", "OPERADOR")

                // CONSULTAS E DEMAIS ROTAS
                // EXIGEM AUTENTICAÇÃO
                .anyRequest().authenticated()
            )

            // LOGIN
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/painel", true)
                .failureUrl("/login?error")
                .permitAll()
            )

            // LOGOUT
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }

    // =====================================
    // CRIPTOGRAFIA DAS SENHAS
    // =====================================

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // =====================================
    // ADMIN ORIGINAL + USUÁRIOS MYSQL
    // =====================================

    @Bean
    public UserDetailsService userDetailsService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder encoder,

            @Value("${sigesamu.admin.email}")
            String emailAdmin,

            @Value("${sigesamu.admin.password}")
            String senhaAdmin) {

        String adminNormalizado = emailAdmin
                .trim()
                .toLowerCase(Locale.ROOT);

        String senhaAdminCriptografada =
                encoder.encode(senhaAdmin);

        return emailInformado -> {

            if (emailInformado == null
                    || emailInformado.isBlank()) {

                throw new UsernameNotFoundException(
                    "Usuário não encontrado"
                );
            }

            String email = emailInformado
                    .trim()
                    .toLowerCase(Locale.ROOT);

            // ADMINISTRADOR ORIGINAL
            if (email.equals(adminNormalizado)) {

                return User.withUsername(adminNormalizado)
                        .password(senhaAdminCriptografada)
                        .roles("ADMIN")
                        .build();
            }

            // USUÁRIOS DO MYSQL
            Usuario usuario = usuarioRepository
                    .findByEmailIgnoreCase(email)
                    .orElseThrow(() ->
                        new UsernameNotFoundException(
                            "Usuário não encontrado"
                        )
                    );

            String perfil = usuario.getPerfil();

            if (perfil == null) {
                throw new UsernameNotFoundException(
                    "Perfil não definido"
                );
            }

            perfil = perfil.trim()
                    .toUpperCase(Locale.ROOT);

            if (!"ADMIN".equals(perfil)
                    && !"ATENDENTE".equals(perfil)
                    && !"OPERADOR".equals(perfil)) {

                throw new UsernameNotFoundException(
                    "Perfil inválido"
                );
            }

            return User.withUsername(usuario.getEmail())
                    .password(usuario.getSenha())
                    .roles(perfil)
                    .disabled(!usuario.isAtivo())
                    .build();
        };
    }
}
