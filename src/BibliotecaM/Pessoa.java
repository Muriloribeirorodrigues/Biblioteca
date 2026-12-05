package BibliotecaM;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Pessoa {
    private String CPF;
    private LocalDate Nascimento;
    private String Nome;
    private char Sexo;
    private String Telefone;

    public Pessoa(String nome, String telefone, String cpf, LocalDate nascimento, char sexo){
        this.CPF = cpf;
        this.Nascimento = nascimento;
        this.Nome = nome;
        this.Sexo = sexo;
        this.Telefone = telefone;
    }
    public String getCPF(){
        return CPF;
    }

    private void setCPF(String cpf){
        this.CPF = cpf;
    }

    public LocalDate getNascimento(){
        return Nascimento;
    }

    public void setNascimento(LocalDate nascimento) {
    if (nascimento == null || nascimento.isAfter(LocalDate.now())) {
        throw new IllegalArgumentException("Nascimento invalido");
    }

        this.Nascimento = nascimento;
    }

    public String getNome(){
        return Nome;
    }

    public void setNome(String nome){
        if (nome == null || nome.isBlank()) {
        throw new IllegalArgumentException("Nome invalido");
        }
        this.Nome = nome;
    }

    public char getSexo(){
        return Sexo;
    }

    public void setSexo(char sexo){
        this.Sexo = sexo;
    }

    public String getTelefone(){
        return Telefone;
    }

    public void setTelefone(String telefone){
        if (telefone == null || telefone.isBlank()) {
        throw new IllegalArgumentException("Telefone invalido");
    }
        this.Telefone = telefone;
    }
    public String getNascimentoFormatado() {
    DateTimeFormatter formato =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    return Nascimento.format(formato);
    }
}
