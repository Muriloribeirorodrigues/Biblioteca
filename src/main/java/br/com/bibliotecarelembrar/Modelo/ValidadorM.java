
package br.com.bibliotecarelembrar.Modelo;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

public final class ValidadorM {

    private ValidadorM() {}

    public static String formatarCPF(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF invalido");
        }
        String digitos = cpf.replaceAll("[^\\d]", "");
        if (digitos.length() != 11 || digitos.matches("(\\d)\\1{10}")) {
            throw new IllegalArgumentException("CPF invalido. Deve conter 11 digitos validos.");
        }
        return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "." + digitos.substring(6, 9) + "-" + digitos.substring(9, 11);
    }

    /**
     * Valida ISBN-10 ou ISBN-13 e devolve sempre o formato canonico ISBN-13.
     * Assim, a mesma obra nao pode ser cadastrada duas vezes usando formatos diferentes.
     */
    public static String formatarISBN(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN invalido");
        }

        String valor = isbn.trim().toUpperCase();
        if (!valor.matches("[0-9X\\- ]+")) {
            throw new IllegalArgumentException("ISBN deve conter apenas digitos, hifens ou espacos");
        }

        String digitos = valor.replaceAll("[\\s-]", "");

        if (digitos.length() == 10) {
            if (!digitos.substring(0, 9).matches("\\d{9}")) {
                throw new IllegalArgumentException("ISBN-10 invalido");
            }
            validarISBN10(digitos);
            String base13 = "978" + digitos.substring(0, 9);
            return base13 + calcularDigitoISBN13(base13);
        }

        if (digitos.length() == 13) {
            validarISBN13(digitos);
            return digitos;
        }

        throw new IllegalArgumentException("ISBN deve possuir 10 ou 13 caracteres");
    }

    private static void validarISBN10(String isbn) {
        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += (10 - i) * Character.digit(isbn.charAt(i), 10);
        }

        int digito = (11 - (soma % 11)) % 11;
        char esperado = digito == 10 ? 'X' : (char) ('0' + digito);

        if (isbn.charAt(9) != esperado) {
            throw new IllegalArgumentException("Digito verificador do ISBN-10 invalido");
        }
    }

    private static void validarISBN13(String isbn) {
        String base = isbn.substring(0, 12);
        char esperado = calcularDigitoISBN13(base);
        if (isbn.charAt(12) != esperado) {
            throw new IllegalArgumentException("Digito verificador do ISBN-13 invalido");
        }
    }

    private static char calcularDigitoISBN13(String base) {
        int soma = 0;
        for (int i = 0; i < 12; i++) {
            int numero = Character.digit(base.charAt(i), 10);
            soma += numero * (i % 2 == 0 ? 1 : 3);
        }
        int digito = (10 - (soma % 10)) % 10;
        return (char) ('0' + digito);
    }

    public static String lerCPF(Scanner sc, String mensagem) {
    while (true) {
        System.out.println(mensagem);
        try {
            return ValidadorM.formatarCPF(sc.nextLine());
            } 
            catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public static LocalDate formatarData(String data) {
    if (data == null || data.isBlank()) {
        throw new IllegalArgumentException("Data invalida.");
    }
    String digitos = data.replaceAll("[^\\d]", "");

    if (digitos.length() != 8) {
        throw new IllegalArgumentException("Data invalida.");
    }

    DateTimeFormatter formato =
        DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    String formatada = digitos.substring(0, 2) + "/"
            + digitos.substring(2, 4) + "/"
            + digitos.substring(4, 8);

    try {
        LocalDate date = LocalDate.parse(formatada, formato);

        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "A data nao pode ser no futuro"
            );
        }

        return date;

    } catch (DateTimeParseException e) {
        throw new IllegalArgumentException(
            "Data invalida. Esse dia nao existe no calendario"
        );
    }
    }

    public static LocalDate lerData(Scanner sc, String mensagem) {
    while (true) {
        System.out.println(mensagem);
        try {
            return ValidadorM.formatarData(sc.nextLine());
            } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            }
        }
    }
    public static String formatarTelefone(String telefone){
        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("Telefone invalido.");
        }
        String telefoneFormatado = telefone.replaceAll("[^\\d]", "");
        if(telefoneFormatado.length() != 11){
            throw new IllegalArgumentException("Telefone inválido. Deve conter 11 dígitos.");
        }
        return "(" + telefoneFormatado.substring(0,2) + ")" + telefoneFormatado.substring(2,7) + "-" + telefoneFormatado.substring(7,11);
    }

    public static String lerTelefone(Scanner sc, String mensagem) {
    while (true) {
        System.out.println(mensagem);
        try {
            return ValidadorM.formatarTelefone(sc.nextLine());
            } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            }
        }
    }
    
    public static char lerSexo(Scanner sc, String mensagem){
        while (true){
            System.out.println(mensagem);
            String texto = sc.nextLine().trim().toUpperCase();
            if(texto.equals("M") || texto.equals("F")){
                return texto.charAt(0);
            }
            System.out.println("Digite M ou F");
        }
    }

    public static int lerInt(Scanner sc, String mensagem){
        while (true) { 
            System.out.println(mensagem);
            try {
                int numero = Integer.parseInt(sc.nextLine().trim());

                if (numero < 0){
                    System.out.println("O numero nao pode ser negativo");
                    continue;
                }
                return numero;
            } 
                catch (NumberFormatException e) {
                System.out.println("Digite um numero inteiro");
                }
        }
    }

    public static String lerTextoObrigatorio(Scanner sc, String mensagem){
        while(true){
            System.out.println(mensagem);
            String texto = sc.nextLine().trim();
            if (!texto.isEmpty()){
                return texto;
            }
            System.out.println("Este campo nao pode ficar vazio");
        }
    }

    public static String lerTextoSemNumero(Scanner sc, String mensagem){
        while(true){
            String texto = lerTextoObrigatorio(sc, mensagem);
            if (texto.matches("(?=.*\\p{L})[\\p{L} '.-]+")){
                return texto;
            }
            System.out.println("Esse campo deve conter apenas letras");
        }
    }

    public static String validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " invalido");
        }
            return valor.trim();
    }
}
