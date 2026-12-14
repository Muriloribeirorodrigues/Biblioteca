package br.com.bibliotecarelembrar.Modelo;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ClienteM extends Pessoa {

    public ClienteM(String nome, String telefone, String cpf, LocalDate nascimento, char sexo){
        super(nome, telefone, cpf, nascimento, sexo);
    }
    private static final DateTimeFormatter FORMATO_BR = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public String toCSV() {
        return getNome() + ";" +
            getTelefone() + ";" +
            getCPF() + ";" +
            getNascimento().format(FORMATO_BR) + ";" + 
            getSexo() + ";" +
            isAtivo();
    }

    public static ClienteM fromCSV(String linha) {
        String[] dados = linha.split(";");
        
        String nome = dados[0];
        String telefone = dados[1];
        String cpf = dados[2];
        LocalDate nascimento = LocalDate.parse(dados[3], FORMATO_BR);
        char sexo = dados[4].charAt(0);
        boolean ativo = Boolean.parseBoolean(dados[5]);
        ClienteM cliente = new ClienteM(nome, telefone, cpf, nascimento, sexo);
        
        if (!ativo) {
            cliente.desativar();
        }
        
        return cliente;
    }
}
