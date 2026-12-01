
package br.com.sigesamu;

import java.io.Console;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class TesteSenha {

    public static void main(String[] args) {

        Console console = System.console();

        if (console == null) {
            System.out.println(
                "Execute pelo terminal com Maven ou Java."
            );
            return;
        }

        char[] senha = console.readPassword(
            "Digite a senha cadastrada: "
        );

        String hash = console.readLine(
            "Cole o hash BCrypt do banco: "
        );

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        boolean confere = encoder.matches(
            new String(senha),
            hash
        );

        java.util.Arrays.fill(senha, '\0');

        System.out.println(
            confere
                ? "Senha corresponde ao cadastro."
                : "Senha não corresponde ao cadastro."
        );
    }
}
