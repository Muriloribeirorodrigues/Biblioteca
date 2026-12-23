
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
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class ClienteC {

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
                String sql = """
                    UPDATE Pessoa p
                    SET ativo = TRUE
                    WHERE cpf = ?
                    AND p.ativo = FALSE
                    AND EXISTS (
                        SELECT 1
                        FROM Cliente c
                        WHERE c.id_pessoa = p.id
                    )
                """;
                try {
                Connection conexao = Utilidades.conectarBanco();
                PreparedStatement stm = conexao.prepareStatement(sql);
                stm.setString(1, cpf);
                int linhasalteradas = stm.executeUpdate();
                if(linhasalteradas == 1){
                    existente.ativar();
                    System.out.println("Cadastro reativado com sucesso");
                }else{
                    System.out.println("Nao foi possivel reativar o cadastro");
                }
                } catch(SQLException e){
                    System.out.println("Erro ao reativar cliente " + e.getMessage());
                }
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

    try {

        int idPessoa = inserirBancoDeDados(cpf, nascimento, nome, sexo, telefone);
        clientes.put(cpf, novoCliente);

        System.out.println(
            "Cliente cadastrado com sucesso! ID: " + idPessoa
        );

    } catch (SQLException e) {

        System.out.println(
            "Erro ao cadastrar cliente: " + e.getMessage()
        );
    }
        }

    public int inserirBancoDeDados(String cpf,LocalDate nascimento,String nome,char sexo,String telefone)
        throws SQLException {
            String sql = """
                INSERT INTO Pessoa(cpf,nascimento,nome,sexo,telefone,ativo)
                VALUES(?,?,?,?,?)
                RETURNING id
            """;
            String sqlcliente = """
                INSERT INTO Cliente(id_pessoa)
                VALUES(?)
            """;
        try (Connection conexao = Utilidades.conectarBanco()){
            conexao.setAutoCommit(false);
            try{
                int idPessoa;
                try(PreparedStatement stm = conexao.prepareStatement(sql)){
                    stm.setString(1, cpf);
                    stm.setDate(2, java.sql.Date.valueOf(nascimento));
                    stm.setString(3, nome);
                    stm.setString(4, String.valueOf(sexo));
                    stm.setString(5, telefone);
                    try (ResultSet result = stm.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Nao foi possivel obter o id da pessoa");
                        }
                        idPessoa = result.getInt("id");
                    }
                }
                    try(PreparedStatement stmCliente = conexao.prepareStatement(sqlcliente)){
                        stmCliente.setInt(1, idPessoa);
                        stmCliente.executeUpdate();
                        }
                        conexao.commit();
                        return idPessoa;
            } catch(SQLException e){
                try {
                    conexao.rollback();
                } catch (SQLException erroRollback) {
                    e.addSuppressed(erroRollback);
                }
                throw e;
            }
        }
    }

    public void listarClientes() {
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
        try(Connection conexao = Utilidades.conectarBanco();
            PreparedStatement stm = conexao.prepareStatement(sql);
            ResultSet result = stm.executeQuery()){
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
    }

    public void buscarClientePorCPF(Scanner sc) {

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o CPF do cliente que deseja buscar: "
        );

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
            WHERE p.cpf = ?;
            """;
        try(Connection conexao = Utilidades.conectarBanco();
            PreparedStatement stm = conexao.prepareStatement(sql)){
            stm.setString(1, cpf);
            try(ResultSet result = stm.executeQuery()){
                if(result.next()){
                    System.out.println("id :" + result.getInt("id_pessoa") + ", nome :" + result.getString("nome") +
                        ", cpf: " + result.getString("cpf") + ", nascimento: " + result.getDate("nascimento") + ", sexo: " +
                        result.getString("sexo") + ", telefone: " + result.getString("telefone") + ", ativo: " + result.getBoolean("ativo"));
                }else{
                    System.out.println("Cliente não encontrado");
                }
            }
            }catch(SQLException e){
                System.out.println("Erro ao consultar cliente " + e.getMessage());
        }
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

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o cpf do cliente que deseja remover: "
        );

        ClienteM cliente = buscarPorCPF(cpf);   

        if (emprestimos.possuiEmprestimosAtivos(cpf)) {
            System.out.println(
                "Cliente possui um emprestimo ativo e nao pode ser removido"
            );
            return;
        }

        String sql = """
            UPDATE Pessoa p
            SET ativo = FALSE
            FROM Cliente c
            WHERE p.cpf = ? AND
            c.id_pessoa = p.id AND
            p.ativo = TRUE AND
            NOT EXISTS(
                SELECT 1
                FROM Emprestimo em
                WHERE em.cliente_emprestimo = c.id_pessoa AND
                em.data_devolucao IS NULL
            );
            """;
        try(Connection conexao = Utilidades.conectarBanco();
            PreparedStatement stm = conexao.prepareStatement(sql)){
                stm.setString(1, cpf);
                int linhasalteradas = stm.executeUpdate();

                if(linhasalteradas == 1){
                    

                    if (cliente != null) {
                        cliente.desativar();
                    }
                    
                    System.out.println("Cliente desativado com sucesso");
                } else{
                    System.out.println("Cliente nao encontrado ou possue emprestimo ativo");
                }
            }catch(SQLException e){
                System.out.println("Erro ao desativar cliente " + e.getMessage());
            }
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
                    
                    String novoNome = ValidadorM.lerTextoSemNumero(
                        sc, "Digite o novo nome do cliente: "
                    );
                    String sql = """
                    UPDATE Pessoa p
                    SET nome = ?
                    FROM Cliente c
                    WHERE p.cpf = ? AND
                    c.id_pessoa = p.id
                    """;
                    try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                        stm.setString(1, novoNome);
                        stm.setString(2, cpf);
                        int linhasalteradas = stm.executeUpdate();
                        if(linhasalteradas == 1){
                            cliente.setNome(novoNome);
                            System.out.println("alteracao feita com sucesso");
                    } else{
                        System.out.println("Cliente nao encontrado");
                    }
                    }catch(SQLException e){
                    System.out.println("Erro ao alterar o nome: " + e.getMessage());
                    }
                }

                case 2 -> {
                        String novoTelefone = ValidadorM.lerTelefone(
                            sc, "Digite o novo telefone do cliente: "
                        );
                        String sql = """
                        UPDATE Pessoa p
                        SET telefone = ?
                        FROM Cliente c
                        WHERE p.cpf = ? AND
                        c.id_pessoa = p.id
                        """;
                        try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1, novoTelefone);
                            stm.setString(2, cpf);
                            int linhasalteradas = stm.executeUpdate();
                            if(linhasalteradas == 1){
                                cliente.setTelefone(novoTelefone);
                                System.out.println("alteracao feita com sucesso");
                        } else{
                            System.out.println("Cliente nao encontrado");
                        }
                        }catch(SQLException e){
                        System.out.println("Erro ao alterar o telefone: " + e.getMessage());
                        }
                }

                case 3 -> {
                        LocalDate novoNascimento = ValidadorM.lerData(
                            sc, "Digite a nova data de nascimento do cliente: "
                        );
                        String sql = """
                        UPDATE Pessoa p
                        SET nascimento = ?
                        FROM Cliente c
                        WHERE p.cpf = ? AND
                        c.id_pessoa = p.id
                        """;
                        try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setDate(1, java.sql.Date.valueOf(novoNascimento));
                            stm.setString(2, cpf);
                            int linhasalteradas = stm.executeUpdate();
                            if(linhasalteradas == 1){
                                cliente.setNascimento(novoNascimento);
                                System.out.println("alteracao feita com sucesso");
                        } else{
                            System.out.println("Cliente nao encontrado");
                        }
                        }catch(SQLException e){
                        System.out.println("Erro ao alterar data de nascimento: " + e.getMessage());
                        }
                }

                case 4 -> {
                        char novoSexo = ValidadorM.lerSexo(
                            sc, "Digite o novo sexo do cliente: "
                        );
                        String sql = """
                        UPDATE Pessoa p
                        SET sexo = ?
                        FROM Cliente c
                        WHERE p.cpf = ? AND
                        c.id_pessoa = p.id
                        """;
                        try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1, String.valueOf(novoSexo));
                            stm.setString(2, cpf);
                            int linhasalteradas = stm.executeUpdate();
                            if(linhasalteradas == 1){
                                cliente.setSexo(novoSexo);
                                System.out.println("alteracao feita com sucesso");
                        } else{
                            System.out.println("Cliente nao encontrado");
                        }
                        }catch(SQLException e){
                        System.out.println("Erro ao alterar sexo do cliente: " + e.getMessage());
                        }
                }

                case 5 -> {
                    String novoNome = ValidadorM.lerTextoSemNumero(
                        sc, "Digite o novo nome do cliente: "
                    );
                    String novoTelefone = ValidadorM.lerTelefone(
                            sc, "Digite o novo telefone do cliente: "
                        );
                    LocalDate novoNascimento = ValidadorM.lerData(
                            sc, "Digite a nova data de nascimento do cliente: "
                        );
                    char novoSexo = ValidadorM.lerSexo(
                            sc, "Digite o novo sexo do cliente: "
                        );
                    String sql = """
                        UPDATE Pessoa p
                        SET nome = ?,
                        telefone = ?,
                        nascimento = ?,
                        sexo = ?
                        FROM Cliente c
                        WHERE p.cpf = ? AND
                        c.id_pessoa = p.id
                        """;
                        try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1, novoNome);
                            stm.setString(2, novoTelefone);
                            stm.setDate(3, java.sql.Date.valueOf(novoNascimento));
                            stm.setString(4, String.valueOf(novoSexo));
                            stm.setString(5, cpf);
                            int linhasalteradas = stm.executeUpdate();
                            if(linhasalteradas == 1){
                                cliente.setNome(novoNome);
                                cliente.setTelefone(novoTelefone);
                                cliente.setNascimento(novoNascimento);
                                cliente.setSexo(novoSexo);
                                System.out.println("alteracao feita com sucesso");
                        } else{
                            System.out.println("Cliente nao encontrado");
                        }
                        }catch(SQLException e){
                        System.out.println("Erro ao alterar dados do cliente: " + e.getMessage());
                        }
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
        String sql = """
            UPDATE Pessoa p
            SET ativo = TRUE
            FROM Cliente c
            WHERE p.cpf = ? AND
            c.id_pessoa = p.id AND
            p.ativo = FALSE
            """;
            try(Connection conexao = Utilidades.conectarBanco();
                PreparedStatement stm = conexao.prepareStatement(sql)){
                stm.setString(1, cpf);
                int linhasalteradas = stm.executeUpdate();

                if(linhasalteradas == 1){
                    cliente.ativar();
                    System.out.println("Cliente reativado com sucesso");
                } else{
                    System.out.println("Cliente nao encontrado ou ja esta ativo");
                }
            }catch(SQLException e){
                System.out.println("Erro ao reativar cliente " + e.getMessage());
            }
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
