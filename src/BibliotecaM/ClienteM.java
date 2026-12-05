package BibliotecaM;
import java.time.LocalDate;

public class ClienteM extends Pessoa {

    private boolean ativo = true;

    public ClienteM(String nome, String telefone, String cpf, LocalDate nascimento, char sexo){
        super(nome, telefone, cpf, nascimento, sexo);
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
    
    public void printCliente(){
        System.out.println("Nome: "+this.getNome());
        System.out.println("Telefone: "+this.getTelefone());
        System.out.println("CPF: "+this.getCPF());
        System.out.println("Nascimento: "+this.getNascimentoFormatado());
        System.out.println("Sexo: "+this.getSexo());
    }
}
