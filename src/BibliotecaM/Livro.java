package BibliotecaM;
import java.util.Scanner;

public class Livro {
     private String NomeDoLivro;
     private String Autor;
     private String Genero;
     private int Quantidade;

     public Livro(String nomedolivro, String autor, String genero, int quantidade){
          if(quantidade < 0){
               throw new IllegalArgumentException("Quantidade nao pode ser negativa");
          }
          this.NomeDoLivro = nomedolivro;
          this.Autor = autor;
          this.Genero = genero;
          this.Quantidade = quantidade;
     }

     public String getNomeDoLivro(){
          return NomeDoLivro;
     }

     public void SetNomeDoLivro (String nomedolivro){
          NomeDoLivro = nomedolivro;
     }

     public String getAutor(){
          return Autor;
     }

     public void SetAutor (String autor){
          Autor = autor;
     }

     public String getGenero(){
          return Genero;
     }

     public void SetGenero (String genero){
          Genero = genero;
     }

     public int getQuantidade(){
          return Quantidade;
     }

     private void setQuantidade(int quantidade){
          if(quantidade < 0){
               throw new IllegalArgumentException("Quantidade nao pode ser negativa");
          }
          Quantidade = quantidade;
     }

     public void printBiblioteca(){
          System.out.println("NomeDoLivro: "+this.getNomeDoLivro());
          System.out.println("Autor: "+this.getAutor());
          System.out.println("Genero: "+this.getGenero());
          System.out.println("Quantidade: "+this.getQuantidade());
     }

     public void emprestarExemplar(){
          if(Quantidade <= 0){
               throw new IllegalStateException("Nao ha exemplates disponiveis para emprestimos");
          }
          Quantidade--;
     }

     public void devolverExemplar(){
          Quantidade++;
     }

     public void adicionarEstoque(Scanner sc){
          int quantidadeAdicional = ValidadorM.lerInt(sc);
          this.setQuantidade(this.getQuantidade() + quantidadeAdicional);
          System.out.println("Foram adicionados " + quantidadeAdicional + " do livro " + this.getNomeDoLivro() + " , totalizando " + this.getQuantidade());
     }

     public void diminuirEstoque(Scanner sc){
          int quantidadeRetirada = ValidadorM.lerInt(sc) ;
          if (quantidadeRetirada > this.getQuantidade()){
          System.out.println("Estoque insuficiente. Só há " + this.getQuantidade() + " unidade no estoque.");
          }
          else{
          this.setQuantidade(this.getQuantidade() - quantidadeRetirada);
          System.out.println("Foram retirados " + quantidadeRetirada + " do livro " + this.getNomeDoLivro() + " , restando " + this.getQuantidade());
          }
     }

     public void setarQuantidade(int quantidade){
          this.setQuantidade(quantidade);
     }
}
