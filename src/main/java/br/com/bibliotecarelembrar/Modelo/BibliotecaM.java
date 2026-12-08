package main.java.br.com.bibliotecarelembrar.Modelo;

public class BibliotecaM {
     private String nomeDoLivro;
     private String autor;
     private String genero;
     private int quantidade;

     public BibliotecaM(String nomedolivro, String autor, String genero, int quantidade){
          this.nomeDoLivro = validarTexto(nomedolivro,"Nome do livro: " );
          this.autor = validarTexto(autor,"Autor: ");
          this.genero = validarTexto(genero,"Genero: ");
          this.quantidade = validarQuantidade(quantidade);
     }

     public String getNomeDoLivro(){
          return nomeDoLivro;
     }

     public void setNomeDoLivro (String nomedolivro){
          this.nomeDoLivro = validarTexto(nomedolivro,"Nome do livro: " );
     }

     public String getAutor(){
          
          return autor;
     }

     public void setAutor (String autor){
          this.autor = validarTexto(autor,"Autor: ");
     }

     public String getGenero(){
          return genero;
     }

     public void setGenero (String genero){
          this.genero = validarTexto(genero,"Genero: ");
     }

     public int getQuantidade(){
          return quantidade;
     }

     private void setQuantidade(int quantidade){
          this.quantidade = validarQuantidade(quantidade);
     }

     public void printBiblioteca(){
          System.out.println("------//------");
          System.out.println("NomeDoLivro: "+this.getNomeDoLivro());
          System.out.println("Autor: "+this.getAutor());
          System.out.println("Genero: "+this.getGenero());
          System.out.println("Quantidade: "+this.getQuantidade());
     }

     public void emprestarExemplar(){
          if(quantidade <= 0){
               throw new IllegalStateException("Nao ha exemplares disponiveis para emprestimos");
          }
          quantidade--;
     }

     public void devolverExemplar(){
          quantidade++;
     }

     public void adicionarEstoque(int quantidade){
          if (quantidade <= 0) { throw new IllegalArgumentException("Quantidade deve ser maior que zero");
          }
          this.setQuantidade(this.getQuantidade() + quantidade);
     }

     public void diminuirEstoque(int quantidade){
          if (quantidade <= 0) {
               throw new IllegalArgumentException("Quantidade deve ser maior que zero");
          }

          if (quantidade > this.quantidade) {
               throw new IllegalStateException("Estoque insuficiente");
          }
          this.setQuantidade(this.quantidade - quantidade);
     }
     private static String validarTexto(String valor, String campo) {
     if (valor == null || valor.isBlank()) {
          throw new IllegalArgumentException(campo + " invalido");
     }
          return valor.trim();
     }

     private static int validarQuantidade(int quantidade) {
          if (quantidade < 0) {
               throw new IllegalArgumentException(
               "Quantidade nao pode ser negativa"
          );
     }
          return quantidade;
     }
}
