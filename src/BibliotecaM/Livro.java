package BibliotecaM;

public class Livro {
     private String NomeDoLivro;
     private String Autor;
     private String Genero;
     private int Quantidade;

     public Livro(String nomedolivro, String autor, String genero, int quantidade){
          this.NomeDoLivro = validarTexto(nomedolivro,"Nome do livro: " );
          this.Autor = validarTexto(autor,"Autor: ");
          this.Genero = validarTexto(genero,"Genero: ");
          this.Quantidade = validarQuantidade(quantidade);
     }

     public String getNomeDoLivro(){
          return NomeDoLivro;
     }

     public void SetNomeDoLivro (String nomedolivro){
          this.NomeDoLivro = validarTexto(nomedolivro,"Nome do livro: " );
     }

     public String getAutor(){
          
          return Autor;
     }

     public void SetAutor (String autor){
          this.Autor = validarTexto(autor,"Autor: ");
     }

     public String getGenero(){
          return Genero;
     }

     public void SetGenero (String genero){
          this.Genero = validarTexto(genero,"Genero: ");
     }

     public int getQuantidade(){
          return Quantidade;
     }

     private void setQuantidade(int quantidade){
          this.Quantidade = validarQuantidade(quantidade);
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
