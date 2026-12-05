package BibliotecaM;

import java.time.LocalDate;

public class EmpregadoM extends Pessoa{
    
    private String Cargo;
    private boolean ativo = true;

    public EmpregadoM(String nome, String telefone, String cpf, LocalDate nascimento, String cargo, char sexo){
        super(nome, telefone, cpf, nascimento, sexo);
        this.Cargo = validarTexto(cargo, "Cargo: ");
    }

    public String getCargo(){
        return Cargo;
    }

    public void setCargo(String cargo){
        this.Cargo = validarTexto(cargo, "Cargo: ");
    }

    public boolean isAtivo(){
        return ativo;
    }

    public void desativar(){
        this.ativo = false;
    }

    public void ativar(){
        this.ativo = true;
    }
    private static String validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " invalido");
        }
            return valor.trim();
    }

    public void printEmpregado(){
        System.out.println("Nome: "+this.getNome());
        System.out.println("Telefone: "+this.getTelefone());
        System.out.println("CPF: "+this.getCPF());
        System.out.println("Nascimento: "+this.getNascimentoFormatado());
        System.out.println("Cargo: "+this.getCargo());
        System.out.println("Sexo: "+this.getSexo());
    }
}
