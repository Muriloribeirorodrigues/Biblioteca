
package br.com.bibliotecarelembrar.Modelo;

import java.time.LocalDate;

public class ObraM {

    private final String isbn;
    private String nomeDoLivro;
    private String autor;
    private String editora;
    private String genero;
    private int anoPublicacao;

    public ObraM(String isbn, String nomeDoLivro, String autor, String editora, String genero, int anoPublicacao) {

        this.isbn = ValidadorM.formatarISBN(isbn);
        this.nomeDoLivro = ValidadorM.validarTexto(nomeDoLivro, "Nome do livro: ");
        this.autor = ValidadorM.validarTexto(autor, "Autor: ");
        this.editora = ValidadorM.validarTexto(editora, "Editora: ");
        this.genero = ValidadorM.validarTexto(genero, "Genero: ");
        this.anoPublicacao = validarAno(anoPublicacao);
    }

    public String getIsbn() {
        return isbn;
    }

    public String getNomeDoLivro() {
        return nomeDoLivro;
    }

    public String getAutor() {
        return autor;
    }

    public String getEditora() {
        return editora;
    }

    public String getGenero() {
        return genero;
    }

    public int getAnoPublicacao() {
        return anoPublicacao;
    }

    public void setNomeDoLivro(String nomeDoLivro) {
        this.nomeDoLivro = ValidadorM.validarTexto(nomeDoLivro, "Nome do livro: ");
    }

    public void setAutor(String autor) {
        this.autor = ValidadorM.validarTexto(autor, "Autor: ");
    }

    public void setEditora(String editora) {
        this.editora = ValidadorM.validarTexto(editora, "Editora: ");
    }

    public void setGenero(String genero) {
        this.genero = ValidadorM.validarTexto(genero, "Genero: ");
    }

    public void setAnoPublicacao(int anoPublicacao) {
        this.anoPublicacao = validarAno(anoPublicacao);
    }

    private static int validarAno(int anoPublicacao) {
        if (anoPublicacao <= 0 || anoPublicacao > LocalDate.now().getYear()) {
            throw new IllegalArgumentException("Ano de publicacao invalido");
        }

        return anoPublicacao;
    }

    @Override
    public String toString() {
        return "------ Obra ------" +
            "\nISBN: " + isbn +
            "\nNome do livro: " + nomeDoLivro +
            "\nAutor: " + autor +
            "\nEditora: " + editora +
            "\nGenero: " + genero +
            "\nAno de publicacao: " + anoPublicacao;
    }

    public String toCSV(){
        return getIsbn() + ";" +
        getNomeDoLivro() + ";" +
        getAutor() + ";" +
        getEditora() + ";" +
        getGenero() + ";" +
        getAnoPublicacao();
    }

    public static ObraM fromCSV(String linha){
        String dados[] = linha.split(";");

        String isbn = dados[0];
        String nomedolivro = dados[1];
        String autor = dados[2];
        String editora = dados[3];
        String genero = dados[4];
        int anopublicacao = Integer.parseInt(dados[5]);
        ObraM obras = new ObraM(isbn, nomedolivro, autor, editora, genero, anopublicacao);
        return(obras);
    }
}
