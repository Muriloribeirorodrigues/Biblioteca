package br.com.bibliotecarelembrar.Modelo;

public class BibliotecaM {

    private final String codigo;
    private String nome;
    private String endereco;
    private String horarioFuncionamento;

    public BibliotecaM(String codigo, String nome, String endereco, String horarioFuncionamento) {
        this.codigo = validarTexto(codigo, "Codigo: ");
        this.nome = validarTexto(nome, "Nome: ");
        this.endereco = validarTexto(endereco, "Endereco: ");
        this.horarioFuncionamento = validarTexto(horarioFuncionamento, "Horario: ");
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public String getHorarioFuncionamento() {
        return horarioFuncionamento;
    }

    public void setNome(String nome) {
        this.nome = validarTexto(nome, "Nome: ");
    }

    public void setEndereco(String endereco) {
        this.endereco = validarTexto(endereco, "Endereco: ");
    }

    public void setHorarioFuncionamento(String horarioFuncionamento) {
        this.horarioFuncionamento = validarTexto(horarioFuncionamento, "Horario: ");
    }

     private static String validarTexto(String valor, String campo) {
     if (valor == null || valor.isBlank()) {
          throw new IllegalArgumentException(campo + "invalido");
     }

     return valor.trim();
     }

    @Override
    public String toString() {
        return "------ Biblioteca ------" +
            "\nCodigo: " + codigo +
            "\nNome: " + nome +
            "\nEndereco: " + endereco +
            "\nHorario de funcionamento: " + horarioFuncionamento;
    }
}