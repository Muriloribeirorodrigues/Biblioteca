package br.com.bibliotecarelembrar.Modelo;

public class ExemplarM {
    private String tombo;
    private ObraM obra;
    private String localizacao;
    private boolean disponivel = true;
    private boolean ativo = true;

    public ExemplarM(String tombo, String localizacao, ObraM obra){
        this.tombo = tombo;
        this.localizacao = localizacao;
        if (obra == null) {
            throw new IllegalArgumentException("A obra não pode ser nula");
        }
        this.obra = obra;
    }
    public String getTombo(){
        return tombo;
    }
    public ObraM getObra(){
        return obra;
    }
    public String getLocalizacao(){
        return localizacao;
    }
    public boolean isDisponivel(){
        return ativo && disponivel;
    }
    public boolean isAtivo(){
        return ativo;
    }
    public void setLocalizacao(String localizacao){
        this.localizacao = validarTexto(localizacao, "Localizacao: ");
    }
    public void emprestar(){
        if(!ativo){
            throw new IllegalStateException("Exemplar fora de circulacao");
        }
        if(!disponivel){
            throw new IllegalStateException("Exemplar nao esta disponivel para emprestimo");
        }
        disponivel = false;
    }
    public void devolver(){
        if(disponivel){
            throw new IllegalStateException("Exemplar nao esta emprestado");
        }
        disponivel = true;
    }
    public void retirarDeCirculacao(){
        if(!disponivel){
            throw new IllegalStateException("Exemplar nao pode ser retirado de circulacao pois esta emprestado");
        }
        ativo = false;
    }
    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
        throw new IllegalArgumentException(campo + " inválido");
    }
    return valor.trim();
    }
    @Override
    public String toString(){
        return "Tombo: " + tombo +
        "\nObra: " + obra.getTitulo()  +
        "\nLocalização: " + localizacao  +
        "\nDisponível: " + (isDisponivel() ? "Sim" : "Não");
    }
}
