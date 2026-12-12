
package br.com.bibliotecarelembrar.Modelo;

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

        this.cpf = ValidadorM.formatarCPF(cpf);
        this.nascimento = validarNascimento(nascimento);
        this.nome = ValidadorM.validarTexto(nome, "Nome");
        this.sexo = validarSexo(sexo);
        this.telefone = ValidadorM.formatarTelefone(telefone);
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
        this.nome = ValidadorM.validarTexto(nome, "Nome");
    }

    public void setSexo(char sexo) {
        this.sexo = validarSexo(sexo);
    }

    public void setTelefone(String telefone) {
        this.telefone = ValidadorM.formatarTelefone(telefone);
    }

    public String getNascimentoFormatado() {
        return nascimento.format(FORMATO_NASCIMENTO);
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
