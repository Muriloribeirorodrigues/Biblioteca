package br.com.bibliotecarelembrar.Modelo;

import java.time.LocalDate;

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
}
