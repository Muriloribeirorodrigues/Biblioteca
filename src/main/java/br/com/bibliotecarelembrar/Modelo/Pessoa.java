package main.java.br.com.bibliotecarelembrar.Modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public abstract class Pessoa {

    private static final DateTimeFormatter FORMATO_NASCIMENTO =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String cpf;
    private LocalDate nascimento;
    private String nome;
    private char sexo;
    private String telefone;
    private boolean ativo = true;

    public Pessoa(String nome, String telefone, String cpf, LocalDate nascimento, char sexo) {

        this.cpf = validarCPF(cpf);
        this.nascimento = validarNascimento(nascimento);
        this.nome = validarTexto(nome, "Nome");
        this.sexo = validarSexo(sexo);
        this.telefone = validarTelefone(telefone);
    }

    public String getCPF() {
        return cpf;
    }

    public LocalDate getNascimento() {
        return nascimento;
    }

    public String getNome() {
        return nome;
    }

    public char getSexo() {
        return sexo;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setNascimento(LocalDate nascimento) {
        this.nascimento = validarNascimento(nascimento);
    }

    public void setNome(String nome) {
        this.nome = validarTexto(nome, "Nome");
    }

    public void setSexo(char sexo) {
        this.sexo = validarSexo(sexo);
    }

    public void setTelefone(String telefone) {
        this.telefone = validarTelefone(telefone);
    }

    public String getNascimentoFormatado() {
        return nascimento.format(FORMATO_NASCIMENTO);
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " invalido");
        }

        return valor.trim();
    }

    private static String validarCPF(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF invalido");
        }

        String digitos = cpf.replaceAll("\\D", "");

        if (digitos.length() != 11 ||
            digitos.matches("(\\d)\\1{10}")) {
            throw new IllegalArgumentException("CPF invalido");
        }

        return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "." + digitos.substring(6, 9) + "-" + digitos.substring(9, 11);
    }

    private static LocalDate validarNascimento(LocalDate nascimento) {
        if (nascimento == null ||
            nascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Nascimento invalido");
        }

        return nascimento;
    }

    private static char validarSexo(char sexo) {
        char valor = Character.toUpperCase(sexo);

        if (valor != 'M' && valor != 'F') {
            throw new IllegalArgumentException("Sexo invalido");
        }

        return valor;
    }

    private static String validarTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("Telefone invalido");
        }

        String digitos = telefone.replaceAll("\\D", "");

        if (digitos.length() != 11) {
            throw new IllegalArgumentException(
                "Telefone deve possuir 11 digitos"
            );
        }

        return "(" + digitos.substring(0, 2) + ")" + digitos.substring(2, 7) + "-" + digitos.substring(7, 11);
    }

    public boolean isAtivo(){
        return ativo;
    }

    public void desativar(){
        this.ativo = false;
    }

    public void ativar(){
        this.ativo = true;
    }

    public static void listarPessoas(List<? extends Pessoa>pessoas){
        if (pessoas == null) {
        throw new IllegalArgumentException("A lista de pessoas nao pode ser nula");
    }

    boolean encontrou = false;

    for (Pessoa pessoa : pessoas) {
        System.out.println(pessoa);
        encontrou = true;
    }

    if (!encontrou) {
        System.out.println("Nenhuma pessoa encontrada");
    }
    }

    @Override
    public String toString() {
        return "Nome: " + nome +
                "\nCPF: " + cpf +
                "\nNascimento: " + getNascimentoFormatado() +
                "\nSexo: " + sexo +
                "\nTelefone: " + telefone;
    }
}