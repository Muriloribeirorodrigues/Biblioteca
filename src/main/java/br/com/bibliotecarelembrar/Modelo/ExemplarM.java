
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

    public boolean isEmprestado() {
        return !disponivel;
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

    public String toCSV() {
        return getTombo() + ";" +
            obra.getIsbn() + ";" +
            biblioteca.getCodigo() + ";" +
            getLocalizacao() + ";" +
            isEmprestado() + ";" +
            isAtivo();
    }

    public static ExemplarM fromCSV(
        String linha,
        ObraM obra,
        BibliotecaM biblioteca
    ) {
        String[] dados = linha.split(";", -1);
        if (dados.length != 6) {
            throw new IllegalArgumentException("Linha de exemplar invalida");
        }
        if (obra == null || biblioteca == null) {
            throw new IllegalArgumentException("Obra e biblioteca sao obrigatorias");
        }

        String tombo = dados[0];
        String isbn = dados[1];
        String codigoBiblioteca = dados[2];
        String localizacao = dados[3];
        boolean emprestado = Boolean.parseBoolean(dados[4]);
        boolean ativo = Boolean.parseBoolean(dados[5]);

        if (!obra.getIsbn().equals(isbn) ||
            !biblioteca.getCodigo().equalsIgnoreCase(codigoBiblioteca)) {
            throw new IllegalArgumentException(
                "Obra ou biblioteca da linha CSV nao corresponde ao exemplar"
            );
        }
        if (emprestado && !ativo) {
            throw new IllegalArgumentException(
                "Um exemplar fora de circulacao nao pode estar emprestado"
            );
        }

        ExemplarM exemplar = new ExemplarM(
            tombo, localizacao, obra, biblioteca
        );

        if (emprestado) {
            exemplar.emprestarExemplar();
        }
        if (!ativo) {
            exemplar.retirarDeCirculacao();
        }

        return exemplar;
    }
}
