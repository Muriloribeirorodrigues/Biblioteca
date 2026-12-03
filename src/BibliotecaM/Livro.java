package BibliotecaM;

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

     public void adicionarEstoque(int quantidade){
          if (quantidade <= 0) {
          throw new IllegalArgumentException(
          "Quantidade deve ser maior que zero"
          );
          }
          this.setQuantidade(this.getQuantidade() + quantidade);
     }

     public void diminuirEstoque(int quantidade){
          if (quantidade <= 0) {
               throw new IllegalArgumentException("Quantidade deve ser maior que zero");
          }

          if (quantidade > Quantidade) {
               throw new IllegalStateException("Estoque insuficiente");
          }
          this.setQuantidade(Quantidade - quantidade);
     }

     public void setarQuantidade(int quantidade){
          this.setQuantidade(quantidade);
     }
}
