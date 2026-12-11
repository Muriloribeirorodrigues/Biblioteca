package br.com.bibliotecarelembrar.Modelo;

public class BibliotecaM {

     private final String codigo;
     private String nome;
     private String endereco;
     private String horarioFuncionamento;

     public BibliotecaM(String codigo, String nome, String endereco, String horarioFuncionamento
     ) {
          this.codigo = validarTexto(codigo, "Código");
          this.nome = validarTexto(nome, "Nome");
          this.endereco = validarTexto(endereco, "Endereço");
          this.horarioFuncionamento =
          validarTexto(horarioFuncionamento, "Horário de funcionamento");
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
          this.nome = validarTexto(nome, "Nome");
     }

     public void setEndereco(String endereco) {
          this.endereco = validarTexto(endereco, "Endereço");
     }

     public void setHorarioFuncionamento(String horario) {
          this.horarioFuncionamento =
               validarTexto(horario, "Horário de funcionamento");
     }

     private static String validarTexto(String valor, String campo) {
          if (valor == null || valor.isBlank()) {
               throw new IllegalArgumentException(campo + " inválido");
     }

     return valor.trim();
     }
}