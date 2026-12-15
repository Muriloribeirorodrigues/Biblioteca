package br.com.bibliotecarelembrar.Modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class EmpregadoM extends Pessoa{
    
    private String cargo;

    public EmpregadoM(String nome, String telefone, String cpf, LocalDate nascimento, String cargo, char sexo){
        super(nome, telefone, cpf, nascimento, sexo);
        this.cargo = ValidadorM.validarTexto(cargo, "Cargo: ");
    }

    public String getCargo(){
        return cargo;
    }

    public void setCargo(String cargo){
        this.cargo = ValidadorM.validarTexto(cargo, "Cargo: ");
    }

    @Override
    public String toString(){
        return super.toString() + "\nCargo: " + cargo;
    }

    private static final DateTimeFormatter FORMATO_BR = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public String toCSV() {
        return getNome() + ";" +
            getTelefone() + ";" +
            getCPF() + ";" +
            getNascimento().format(FORMATO_BR) + ";" + 
            getCargo() + ";" +
            getSexo() + ";" +
            isAtivo();
    }

        public static EmpregadoM fromCSV(String linha) {
        String[] dados = linha.split(";", -1);
        if (dados.length != 7) {
            throw new IllegalArgumentException("Linha de empregado invalida");
        }

        String nome = dados[0];
        String telefone = dados[1];
        String cpf = dados[2];
        LocalDate nascimento = LocalDate.parse(dados[3], FORMATO_BR);
        String cargo = dados[4];
        char sexo = dados[5].charAt(0);
        boolean ativo = Boolean.parseBoolean(dados[6]);

        EmpregadoM empregado = new EmpregadoM(
            nome, telefone, cpf, nascimento, cargo, sexo
        );

        if (!ativo) {
            empregado.desativar();
        }

        return empregado;
    }
}
