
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

    public static String formatarISBN(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN invalido");
        }

        String valor = isbn.trim().toUpperCase();
        if (!valor.matches("[0-9X\\- ]+")) {
            throw new IllegalArgumentException("ISBN deve conter apenas digitos, hifens ou espacos");
        }

        String digitos = valor.replaceAll("[\\s-]", "");

        if (digitos.length() == 13) {
            return digitos;
        }

        throw new IllegalArgumentException("ISBN deve possuir 10 ou 13 caracteres");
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
