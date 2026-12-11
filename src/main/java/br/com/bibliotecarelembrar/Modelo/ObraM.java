package br.com.bibliotecarelembrar.Modelo;

public class ObraM {

    private final String isbn;
    private String nomeDoLivro;
    private String autor;
    private String editora;
    private String genero;
    private int anoPublicacao;

    public ObraM(String isbn, String nomeDoLivro, String autor, String editora, String genero, int anoPublicacao) {

        this.isbn = validarTexto(isbn, "ISBN: ");
        this.nomeDoLivro = validarTexto(nomeDoLivro, "Nome do livro: ");
        this.autor = validarTexto(autor, "Autor: ");
        this.editora = validarTexto(editora, "Editora: ");
        this.genero = validarTexto(genero, "Genero: ");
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
        this.nomeDoLivro = validarTexto(nomeDoLivro, "Nome do livro: ");
    }

    public void setAutor(String autor) {
        this.autor = validarTexto(autor, "Autor: ");
    }

    public void setEditora(String editora) {
        this.editora = validarTexto(editora, "Editora: ");
    }

    public void setGenero(String genero) {
        this.genero = validarTexto(genero, "Genero: ");
    }

    public void setAnoPublicacao(int anoPublicacao) {
        this.anoPublicacao = validarAno(anoPublicacao);
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + "invalido");
        }

        return valor.trim();
    }

    private static int validarAno(int anoPublicacao) {
        if (anoPublicacao <= 0) {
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
}