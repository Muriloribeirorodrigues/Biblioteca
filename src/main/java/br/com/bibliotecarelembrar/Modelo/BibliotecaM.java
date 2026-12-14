
package br.com.bibliotecarelembrar.Modelo;

public class BibliotecaM {

    private final String codigo;
    private String nome;
    private String endereco;
    private String horarioFuncionamento;

    public BibliotecaM(String codigo, String nome, String endereco, String horarioFuncionamento) {
        this.codigo = ValidadorM.validarTexto(codigo, "Codigo: ");
        this.nome = ValidadorM.validarTexto(nome, "Nome: ");
        this.endereco = ValidadorM.validarTexto(endereco, "Endereco: ");
        this.horarioFuncionamento = ValidadorM.validarTexto(horarioFuncionamento, "Horario: ");
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public String getHorarioFuncionamento() {
        return horarioFuncionamento;
    }

    public void setNome(String nome) {
        this.nome = ValidadorM.validarTexto(nome, "Nome: ");
    }

    public void setEndereco(String endereco) {
        this.endereco = ValidadorM.validarTexto(endereco, "Endereco: ");
    }

    public void setHorarioFuncionamento(String horarioFuncionamento) {
        this.horarioFuncionamento = ValidadorM.validarTexto(horarioFuncionamento, "Horario: ");
    }

    @Override
    public String toString() {
        return "\nCodigo: " + codigo +
            "\nNome: " + nome +
            "\nEndereco: " + endereco +
            "\nHorario de funcionamento: " + horarioFuncionamento;
    }

    public String toCSV(){
        return getCodigo() + ";" +
        getNome() + ";" +
        getEndereco() + ";" +
        getHorarioFuncionamento();
    }

    public static BibliotecaM fromCSV(String linha){
        String[] dados = linha.split(";");

        String codigo = dados[0];
        String nome = dados[1];
        String endereco = dados[2];
        String horarioFuncionamento = dados[3];
        BibliotecaM biblioteca = new BibliotecaM(codigo, nome, endereco, horarioFuncionamento);
        return biblioteca;
    }
}
