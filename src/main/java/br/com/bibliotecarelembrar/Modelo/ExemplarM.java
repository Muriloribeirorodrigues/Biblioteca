package br.com.bibliotecarelembrar.Modelo;

public class ExemplarM {

    private final String tombo;
    private final ObraM obra;
    private final BibliotecaM biblioteca;

    private String localizacao;
    private boolean disponivel = true;
    private boolean ativo = true;

    public ExemplarM(String tombo, String localizacao, ObraM obra, BibliotecaM biblioteca) {

        this.tombo = validarTexto(tombo, "Tombo: ");
        this.localizacao = validarTexto(localizacao, "Localizacao: ");

        if (obra == null || biblioteca == null) {
            throw new IllegalArgumentException("Obra e biblioteca sao obrigatorias");
        }

        this.obra = obra;
        this.biblioteca = biblioteca;
    }

    public String getTombo() {
        return tombo;
    }

    public ObraM getObra() {
        return obra;
    }

    public BibliotecaM getBiblioteca() {
        return biblioteca;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public boolean isDisponivel() {
        return ativo && disponivel;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = validarTexto(localizacao, "Localizacao: ");
    }

    public void emprestarExemplar() {
        if (!ativo) {
            throw new IllegalStateException("Exemplar fora de circulacao");
        }

        if (!disponivel) {
            throw new IllegalStateException("Exemplar nao esta disponivel");
        }

        disponivel = false;
    }

    public void devolverExemplar() {
        if (disponivel) {
            throw new IllegalStateException("Exemplar nao esta emprestado");
        }

        disponivel = true;
    }

    public void retirarDeCirculacao() {
        if (!disponivel) {
            throw new IllegalStateException(
                "Exemplar emprestado nao pode ser retirado de circulacao"
            );
        }

        ativo = false;
    }

    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + "invalido");
        }

        return valor.trim();
    }

    @Override
    public String toString() {
        return "------ Exemplar ------" +
            "\nTombo: " + tombo +
            "\nObra: " + obra.getNomeDoLivro() +
            "\nBiblioteca: " + biblioteca.getNome() +
            "\nLocalizacao: " + localizacao +
            "\nDisponivel: " + (isDisponivel() ? "Sim" : "Nao") +
            "\nEm circulacao: " + (ativo ? "Sim" : "Nao");
    }
}