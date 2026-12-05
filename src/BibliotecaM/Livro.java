package BibliotecaM;

public class Livro {
     private String NomeDoLivro;
     private String Autor;
     private String Genero;
     private int Quantidade;

     public Livro(String nomedolivro, String autor, String genero, int quantidade){
          this.NomeDoLivro = nomedolivro;
          this.Autor = autor;
          this.Genero = genero;
          this.Quantidade = quantidade;
     }

     public String getNomeDoLivro(){
          return NomeDoLivro;
     }

     public void SetNomeDoLivro (String nomedolivro){
          if (nomedolivro == null || nomedolivro.isBlank()) {
          throw new IllegalArgumentException("nomedolivro invalido");
          }
          NomeDoLivro = nomedolivro;
     }

     public String getAutor(){
          
          return Autor;
     }

     public void SetAutor (String autor){
          if (autor == null || autor.isBlank()) {
          throw new IllegalArgumentException("Autor invalido");
     }
          Autor = autor;
     }

     public String getGenero(){
          return Genero;
     }

     public void SetGenero (String genero){
          if (genero == null || genero.isBlank()) {
          throw new IllegalArgumentException("genero invalido");
     }
          Genero = genero;
     }

     public int getQuantidade(){
          return Quantidade;
     }

     public void setQuantidade(int quantidade){
          if(quantidade < 0){
               throw new IllegalArgumentException("Quantidade nao pode ser negativa");
          }
          Quantidade = quantidade;
     }

     public void printBiblioteca(){
          System.out.println("------//------");
          System.out.println("NomeDoLivro: "+this.getNomeDoLivro());
          System.out.println("Autor: "+this.getAutor());
          System.out.println("Genero: "+this.getGenero());
          System.out.println("Quantidade: "+this.getQuantidade());
     }

     public void emprestarExemplar(){
          if(Quantidade <= 0){
               throw new IllegalStateException("Nao ha exemplares disponiveis para emprestimos");
          }
          Quantidade--;
     }

     public void devolverExemplar(){
          Quantidade++;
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

          if (quantidade > Quantidade) {
               throw new IllegalStateException("Estoque insuficiente");
          }
          this.setQuantidade(Quantidade - quantidade);
     }
}
