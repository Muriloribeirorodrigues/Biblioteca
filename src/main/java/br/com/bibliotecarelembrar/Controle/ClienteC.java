
package br.com.bibliotecarelembrar.Controle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import br.com.bibliotecarelembrar.Modelo.ClienteM;
import br.com.bibliotecarelembrar.Modelo.Pessoa;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class ClienteC {

    static {
        try {
            Utilidades.conectarBanco();
        } catch (SQLException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final Map<String, ClienteM> clientes = new LinkedHashMap<>();

    public void cadastrarCliente(Scanner sc) {

        String cpf = ValidadorM.lerCPF(sc, "CPF: ");

        ClienteM existente = clientes.get(cpf);

        if (existente != null) {
            if (existente.isAtivo()) {
                System.out.println("CPF cadastrado");
                return;
            }

            System.out.println("Existe um cadastro inativo com esse cpf");

            String resposta = ValidadorM.lerTextoSemNumero(
                sc, "Deseja reativar esse cadastro? (S/N)"
            );

            if (resposta.equalsIgnoreCase("S")) {
                existente.ativar();
                System.out.println("Cadastro reativado com sucesso");
            } else if (resposta.equalsIgnoreCase("N")) {
                System.out.println("Operacao cancelada");
            } else {
                throw new IllegalArgumentException("Opcao invalida");
            }

            return;
        }

        String nome = ValidadorM.lerTextoSemNumero(sc, "Nome: ");
        String telefone = ValidadorM.lerTelefone(sc, "Telefone: ");
        LocalDate nascimento = ValidadorM.lerData(sc, "Data de nascimento: ddmmaaaa");
        char sexo = ValidadorM.lerSexo(
            sc, "Digite M (Masculino) ou F (Feminino)"
        );

        ClienteM novoCliente = new ClienteM(
            nome, telefone, cpf, nascimento, sexo
        );
        

        clientes.put(cpf, novoCliente);

        System.out.println("Cliente cadastrado");
    }

    public void listarClientes() {

        if (semClientes()) {
            return;
        }

        String sql = """
            SELECT
                c.id_pessoa,
                p.nome,
                p.cpf,
                p.nascimento,
                p.sexo,
                p.telefone,
                p.ativo
            FROM Cliente c
            INNER JOIN Pessoa p ON c.id_pessoa = p.id
            """;
        try{
            Connection conexao = Utilidades.conectarBanco();
            PreparedStatement stm = conexao.prepareStatement(sql);
            ResultSet result = stm.executeQuery();
            boolean encontrou = false;
            while(result.next()){
                encontrou = true;
                System.out.println("id :" + result.getInt("id_pessoa") + ", nome :" + result.getString("nome") +
                    ", cpf: " + result.getString("cpf") + ", nascimento: " + result.getDate("nascimento") + ", sexo: " +
                    result.getString("sexo") + ", telefone: " + result.getString("telefone") + ", ativo: " + result.getBoolean("ativo"));
            }
            if(!encontrou){
                System.out.println("Nenhum cliente cadastrado");
            }
        }catch(SQLException e){
            System.out.println("Erro ao consultar cliente " + e.getMessage());
        }
        List<ClienteM> ativos = clientes.values()
            .stream()
            .filter(ClienteM::isAtivo)
            .toList();

        Pessoa.listarPessoas(ativos);
        
    }

    public void buscarClientePorCPF(Scanner sc) {

        if (semClientes()) {
            return;
        }

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o CPF do cliente que deseja buscar: "
        );

        ClienteM encontrado = buscarPorCPF(cpf);

        if (encontrado == null) {
            System.out.println("Cliente nao encontrado");
            return;
        }

        System.out.println(encontrado);
    }

    public ClienteM buscarPorCPF(String cpf) {

        if (cpf == null) {
            return null;
        }

        ClienteM cliente = clientes.get(cpf);

        if (cliente != null && cliente.isAtivo()) {
            return cliente;
        }

        return null;
    }

        public ClienteM buscarCadastroPorCPF(String cpf) {
        if (cpf == null) {
            return null;
        }
        return clientes.get(cpf);
    }

    public void removerClientePorCPF(Scanner sc, EmprestimoC emprestimos) {

        if (semClientes()) {
            return;
        }

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o cpf do cliente que deseja remover: "
        );

        ClienteM cliente = buscarPorCPF(cpf);

        if (cliente == null) {
            System.out.println("Cliente nao encontrado");
            return;
        }

        if (emprestimos.possuiEmprestimosAtivos(cpf)) {
            System.out.println(
                "Cliente possui um emprestimo ativo e nao pode ser removido"
            );
            return;
        }

        cliente.desativar();

        System.out.println("Cliente removido com sucesso!");
    }

    public void atualizarDadosCliente(Scanner sc) {

        if (semClientes()) {
            return;
        }

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o CPF do cliente que deseja atualizar: "
        );

        ClienteM cliente = buscarPorCPF(cpf);

        if (cliente == null) {
            System.out.println("Cliente nao encontrado");
            return;
        }

        int opcao = 0;

        while (opcao != 6) {

            System.out.println("1 - Atualizar nome do cliente");
            System.out.println("2 - Atualizar telefone do cliente");
            System.out.println("3 - Atualizar data de nascimento do cliente");
            System.out.println("4 - Atualizar sexo do cliente");
            System.out.println("5 - Atualizar tudo");
            System.out.println("6 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {
                case 1 -> {
                    cliente.setNome(
                        ValidadorM.lerTextoSemNumero(
                            sc, "Digite o novo nome do cliente: "
                        )
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 2 -> {
                    cliente.setTelefone(
                        ValidadorM.lerTelefone(
                            sc, "Digite o novo telefone do cliente: "
                        )
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 3 -> {
                    cliente.setNascimento(
                        ValidadorM.lerData(
                            sc, "Digite a nova data de nascimento do cliente: "
                        )
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 4 -> {
                    cliente.setSexo(
                        ValidadorM.lerSexo(
                            sc, "Digite o novo sexo do cliente: "
                        )
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 5 -> {
                    cliente.setNome(
                        ValidadorM.lerTextoSemNumero(
                            sc, "Digite o novo nome do cliente: "
                        )
                    );
                    cliente.setTelefone(
                        ValidadorM.lerTelefone(
                            sc, "Digite o novo telefone do cliente: "
                        )
                    );
                    cliente.setNascimento(
                        ValidadorM.lerData(
                            sc, "Digite a nova data de nascimento do cliente: "
                        )
                    );
                    cliente.setSexo(
                        ValidadorM.lerSexo(
                            sc, "Digite o novo sexo do cliente: "
                        )
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 6 -> System.out.println("Voltar");

                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private boolean semClientes() {

        for (ClienteM cliente : clientes.values()) {
            if (cliente.isAtivo()) {
                return false;
            }
        }

        System.out.println("Sem clientes ativos");
        return true;
    }

    public void reativarCadastro(Scanner sc) {

        boolean encontrou = false;

        for (ClienteM cliente : clientes.values()) {
            if (!cliente.isAtivo()) {
                System.out.println(cliente);
                encontrou = true;
            }
        }

        if (!encontrou) {
            System.out.println("Nao existem clientes inativos");
            return;
        }

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o cpf que deseja reativar: "
        );

        ClienteM cliente = clientes.get(cpf);

        if (cliente == null) {
            System.out.println("Nao existe esse CPF no sistema");
            return;
        }

        if (cliente.isAtivo()) {
            System.out.println("Cliente ja esta ativo");
            return;
        }

        cliente.ativar();

        System.out.println("Cliente reativado com sucesso");
    }

    public void salvarDados(){
        List<String> linhas = clientes.values()
            .stream()
            .map(ClienteM::toCSV)
            .toList();

        Utilidades.salvarLinhas("Clientes.txt", linhas);
    }

    public void carregarDados() {
        clientes.clear();

        for (String linha : Utilidades.lerLinhas("Clientes.txt")) {
            ClienteM cliente = ClienteM.fromCSV(linha);
            clientes.put(cliente.getCPF(), cliente);
        }
    }

    
}
