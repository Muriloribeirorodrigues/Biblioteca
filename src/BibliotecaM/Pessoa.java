package BibliotecaM;

public class Pessoa {
    private String CPF;
    private String Nascimento;
    private String Nome;
    private char Sexo;
    private String Telefone;

    public Pessoa(String nome, String telefone, String cpf, String nascimento, char sexo){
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

    public String getNascimento(){
        return Nascimento;
    }

    public void setNascimento(String nascimento){
        if (nascimento == null || nascimento.isBlank()) {
        throw new IllegalArgumentException("nascimento invalido");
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
}
