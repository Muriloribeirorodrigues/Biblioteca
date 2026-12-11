package br.com.bibliotecarelembrar.Modelo;

public class ObraM {
    private String isbn;
    private String titulo;
    private String autor;
    private String editora;
    private String genero;
    private int anoPublicacao;

    public ObraM(String isbn,String titulo, String autor, String editora, String genero, int anoPublicacao){
        this.isbn = validarTexto(isbn, "ISBN: ");
        this.titulo = validarTexto(titulo, "Titulo ");
        this.autor = validarTexto(autor, "Autor");
        this.editora = validarTexto(editora, "Editora");
        this.genero = validarTexto(genero, "Gênero");
        this.anoPublicacao = validarAno(anoPublicacao);
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitulo() {
        return titulo;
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

    public void setTitulo(String titulo) {
        this.titulo = validarTexto(titulo, "Título");
    }

    public void setAutor(String autor) {
        this.autor = validarTexto(autor, "Autor");
    }

    public void setEditora(String editora) {
        this.editora = validarTexto(editora, "Editora");
    }

    public void setGenero(String genero) {
        this.genero = validarTexto(genero, "Gênero");
    }

    public void setAnoPublicacao(int ano) {
        this.anoPublicacao = validarAno(ano);
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " inválido");
        }

        return valor.trim();
    }

    private static int validarAno(int ano) {
        if (ano <= 0) {
            throw new IllegalArgumentException("Ano de publicação inválido");
        }

        return ano;
    }

    @Override
    public String toString(){
        return"Titulo" + titulo +
        "\nISBN" + isbn +
        "\nAuto" + autor +
        "\nEditora: " + editora +
        "\nGênero: " + genero +
        "\nAno: " + anoPublicacao;
    }
}
