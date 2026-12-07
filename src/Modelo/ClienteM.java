package Modelo;
import java.time.LocalDate;

public class ClienteM extends Pessoa {

    public ClienteM(String nome, String telefone, String cpf, LocalDate nascimento, char sexo){
        super(nome, telefone, cpf, nascimento, sexo);
    }
    
    @Override 
    public String toString(){
        return super.toString();
    }
}
