
package br.com.bibliotecarelembrar.Modelo;

public class ExemplarM {

    private final String tombo;
    private final ObraM obra;
    private final BibliotecaM biblioteca;

    private String localizacao;
    private boolean disponivel = true;
    private boolean ativo = true;

    public ExemplarM(String tombo, String localizacao, ObraM obra, BibliotecaM biblioteca) {

        this.tombo = ValidadorM.validarTexto(tombo, "Tombo: ");
        this.localizacao = ValidadorM.validarTexto(localizacao, "Localizacao: ");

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
        this.localizacao = ValidadorM.validarTexto(localizacao, "Localizacao: ");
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

    public String toCSV(){
        return getTombo() + ";" +
        obra.getNomeDoLivro() + ";" +
        biblioteca.getNome() + ";" +
        getLocalizacao() + ";" +
        isDisponivel() + ";" +
        isAtivo();
    }

    public static ExemplarM fromCSV(String linha, ObraM obra, BibliotecaM biblioteca){
        String dados[] = linha.split(";");

        String tombo = dados[0];
        String localizacao = dados[3];
        boolean disponivel = Boolean.parseBoolean(dados[4]);
        boolean ativo = Boolean.parseBoolean(dados[5]);
        ExemplarM exemplar = new ExemplarM(tombo, localizacao, obra, biblioteca);

        if (!disponivel) {
            exemplar.emprestarExemplar();
        }

        if (!ativo) {
            exemplar.retirarDeCirculacao();
        }

        return exemplar;
    }
}
