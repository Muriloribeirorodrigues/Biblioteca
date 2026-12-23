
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

import br.com.bibliotecarelembrar.Modelo.EmpregadoM;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class EmpregadoC {

    private final Map<String, EmpregadoM> empregados = new LinkedHashMap<>();

    public void cadastrarEmpregado(Scanner sc) {

        String cpf = ValidadorM.lerCPF(sc, "CPF: ");

        EmpregadoM existente = empregados.get(cpf);

        if (existente != null) {
            if (existente.isAtivo()) {
                System.out.println("Cpf ja cadastrado");
                return;
            }

            System.out.println("Ja existe um cadastro inativo com esse cpf");

            String resposta = ValidadorM.lerTextoObrigatorio(
                sc, "Deseja reativar esse cadastro? (S/N)"
            );

            if (resposta.equalsIgnoreCase("S")) {
                String sql = """
                UPDATE Pessoa p
                SET ativo = TRUE
                WHERE cpf = ? AND
                p.ativo = FALSE AND
                EXISTS(
                    SELECT 1
                    FROM Cliente c
                    WHERE c.id_pessoa = p.id)
                """;
                try{
                Connection conexao = Utilidades.conectarBanco();
                PreparedStatement stm = conexao.prepareStatement(sql);
                stm.setString(1, cpf);
                int linhasalteradas = stm.executeUpdate();
                if(linhasalteradas == 1){
                    existente.ativar();
                    System.out.println("Empregado reativado com sucesso");
                }else{
                    System.out.println("Nao foi possivel reativar o cadastro");
                }
                }catch(SQLException e){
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
        LocalDate nascimento = ValidadorM.lerData(sc, "Data de nascimento: ");
        String cargo = ValidadorM.lerTextoSemNumero(sc, "Cargo: ");
        char sexo = ValidadorM.lerSexo(
            sc, "Digite M (Masculino) ou F (Feminino): "
        );

        EmpregadoM novoEmpregado = new EmpregadoM(
            nome, telefone, cpf, nascimento, cargo, sexo
        );

        try {
            int idPessoa = inserirBancoDeDados(cpf, nascimento, nome, sexo, telefone, cargo);
            empregados.put(novoEmpregado.getCPF(), novoEmpregado);
            System.out.println("Empregado cadastrado.ID: " + idPessoa);
        } catch (Exception e) {
            System.out.println("Erro ao cadastrar cliente: " + e.getMessage());
        }
    }

    public int inserirBancoDeDados(String cpf,LocalDate nascimento,String nome,char sexo,String telefone,String cargo)
        throws SQLException {
            String sql = """
                INSERT INTO Pessoa(cpf,nascimento,nome,sexo,telefone)
                VALUES(?,?,?,?,?)
                RETURNING id
            """;
            String sqlempregado = """
                INSERT INTO Empregado(id_pessoa,cargo)
                VALUES(?,?)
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
                    stm.setString(6,cargo);
                    try (ResultSet result = stm.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Nao foi possivel obter o id da pessoa");
                        }
                        idPessoa = result.getInt("id");
                    }
                }
                    try(PreparedStatement stmCliente = conexao.prepareStatement(sqlempregado)){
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

    public void listarEmpregado() {
        String sql = """
        SELECT e.id_pessoa,
        p.nome,
        p.cpf,
        p.nascimento,
        p.sexo,
        p.telefone,
        p.ativo,
        e.cargo
        FROM Empregado e
        INNER JOIN Pessoa p ON e.id_pessoa = p.id
        """;
        try(Connection conexao = Utilidades.conectarBanco();
            PreparedStatement stm = conexao.prepareStatement(sql);
            ResultSet result = stm.executeQuery()){
                boolean encontrou = false;
                while(result.next()){
                    encontrou = true;
                    System.out.println("id :" + result.getInt("id_pessoa") + ", nome :" + result.getString("nome") +
                    ", cpf: " + result.getString("cpf") + ", nascimento: " + result.getDate("nascimento") + ", sexo: " +
                    result.getString("sexo") + ", telefone: " + result.getString("telefone") + ", ativo: " + result.getBoolean("ativo") +
                    ", Cargo: " + result.getString("cargo"));
                }
                if(!encontrou){
                    System.out.println("Nenhum cliente cadastrado");
                }
            }catch(SQLException e){
            System.out.println("Erro ao consultar cliente " + e.getMessage());
        }
    }

    public void buscarEmpregado(Scanner sc) {
        
        String cpf = ValidadorM.lerCPF(
            sc, "Digite o CPF do cliente que deseja buscar: "
        );

        String sql = """
        SELECT e.id_pessoa,
        p.nome,
        p.cpf,
        p.nascimento,
        p.sexo,
        p.telefone,
        p.ativo,
        e.cargo
        FROM Empregado e
        INNER JOIN Pessoa p ON e.id_pessoa = p.id
        WHERE p.cpf = ?
        """;
        try(Connection conexao = Utilidades.conectarBanco();
            PreparedStatement stm = conexao.prepareStatement(sql)){
                stm.setString(1, cpf);
                try(ResultSet result = stm.executeQuery()){
                    if(result.next()){
                        System.out.println("id :" + result.getInt("id_pessoa") + ", nome :" + result.getString("nome") +
                        ", cpf: " + result.getString("cpf") + ", nascimento: " + result.getDate("nascimento") + ", sexo: " +
                        result.getString("sexo") + ", telefone: " + result.getString("telefone") + ", ativo: " + result.getBoolean("ativo") +
                        ", Cargo: " + result.getString("cargo"));
                    }else{
                        System.out.println("Nenhum cliente cadastrado");
                    }
                }
            }catch(SQLException e){
                System.out.println("Erro ao consultar cliente " + e.getMessage());
        }
    }

    public EmpregadoM buscarEmpregadoPorCPF(String cpf) {

        if (cpf == null) {
            return null;
        }

        EmpregadoM empregado = empregados.get(cpf);

        if (empregado != null && empregado.isAtivo()) {
            return empregado;
        }

        return null;
    }

    public EmpregadoM buscarCadastroPorCPF(String cpf) {
        if (cpf == null) {
            return null;
        }
        return empregados.get(cpf);
    }

    public void removeEmpregado(Scanner sc, EmprestimoC emprestimos) {
        String cpf = ValidadorM.lerCPF(
            sc, "Digite o cpf do empregado que deseja remover: "
        );

        EmpregadoM empregado = buscarEmpregadoPorCPF(cpf);

        if (emprestimos.possuiEmprestimosAtivosEmpregado(cpf)) {
            System.out.println(
                "Empregado possui um emprestimo ativo e nao pode ser removido"
            );
            return;
        }

        String sql = """
        UPDATE Pessoa p
        SET p.ativo = false
        FROM Empregado e
        WHERE p.cpf = ? AND 
        p.id = e.id_pessoa AND
        p.ativo = true AND
        NOT EXISTS(
        SELECT 1
        FROM Emprestimo em
        WHERE em.empregado_emprestimo = e.id_pessoa AND
        em.data_devolucao IS NULL)
        """;
        try(Connection conexao = Utilidades.conectarBanco();
            PreparedStatement stm = conexao.prepareStatement(sql)){
                stm.setString(1, cpf);
                int linhasalteradas = stm.executeUpdate();

                if(linhasalteradas == 1){
                    if(empregado != null){
                        empregado.desativar();
                    }System.out.println("Cliente desativado com sucesso");
                }else{
                    System.out.println("Cliente nao encontrado ou possue emprestimo ativo");
                }
            }catch(SQLException e){
                System.out.println("Erro ao desativar cliente " + e.getMessage());
            }
    }

    public void atualizarDadosEmpregado(Scanner sc) {

        if (semEmpregado()) {
            return;
        }

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o CPF do empregado que deseja atualizar: "
        );

        EmpregadoM empregado = buscarEmpregadoPorCPF(cpf);

        if (empregado == null) {
            System.out.println("Empregado nao encontrado");
            return;
        }

        int opcao = 0;

        while (opcao != 7) {

            System.out.println("1 - Atualizar nome do empregado");
            System.out.println("2 - Atualizar telefone do empregado");
            System.out.println("3 - Atualizar data de nascimento do empregado");
            System.out.println("4 - Atualizar sexo do empregado");
            System.out.println("5 - Atualizar cargo do empregado");
            System.out.println("6 - Alterar tudo");
            System.out.println("7 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {
                case 1 -> {
                    String novoNome = ValidadorM.lerTextoObrigatorio(sc, "Digite o novo nome do cliente: ");
                    String sql = """
                    UPDATE Pessoa p
                    SET p.Nome = ?
                    FROM Empregado e
                    WHERE p.cpf = ? AND
                    p.id = e.id_pessoa
                    """;
                    try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1, novoNome);
                            stm.setString(2, cpf);
                            int linhasalteradas = stm.executeUpdate();

                            if(linhasalteradas == 1){
                                empregado.setNome(novoNome);
                                System.out.println("Nome alterado com sucesso");
                            }else{
                            System.out.println("Cliente nao encontrado");
                            }
                        }catch(SQLException e){
                    System.out.println("Erro ao alterar o nome: " + e.getMessage());
                    }
                }

                case 2 -> {
                    String novoTelefone = ValidadorM.lerTelefone(sc, "Digite o novo telefone do cliente: ");
                    String sql = """
                    UPDATE Pessoa p
                    SET p.telefone = ?
                    FROM Empregado e
                    WHERE p.cpf = ? AND
                    p.id = e.id_pessoa
                    """;
                    try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1, novoTelefone);
                            stm.setString(2, cpf);
                            int linhasalteradas = stm.executeUpdate();
                            if(linhasalteradas == 1){
                                empregado.setTelefone(novoTelefone);
                                System.out.println("Telefone alterado com sucesso");
                            }else{
                            System.out.println("Cliente nao encontrado");
                            }
                        }catch(SQLException e){
                    System.out.println("Erro ao alterar o telefone: " + e.getMessage());
                    }
                }

                case 3 -> {
                    LocalDate novoNascimento = ValidadorM.lerData(sc, "Digite a nova data de nascimento do cliente: ");
                    String sql = """
                    UPDATE Pessoa p
                    SET p.nascimento = ?
                    FROM Empregado e
                    WHERE p.cpf = ? AND
                    p.id = e.id_pessoa
                    """;
                    try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setDate(1, java.sql.Date.valueOf(novoNascimento));
                            stm.setString(2, cpf);
                            int linhasalteradas = stm.executeUpdate();
                            if(linhasalteradas == 1){
                                empregado.setNascimento(novoNascimento);
                                System.out.println("Data de nascimento alterado com sucesso");
                            }else{
                            System.out.println("Cliente nao encontrado");
                            }
                        }catch(SQLException e){
                    System.out.println("Erro ao alterar data de nascimento: " + e.getMessage());
                    }
                }

                case 4 -> {
                    char novoSexo = ValidadorM.lerSexo(sc,"Digite a nova data de nascimento do cliente: ");
                    String sql = """
                    UPDATE Pessoa p
                    SET p.sexo = ?
                    FROM Empregado e
                    WHERE p.cpf = ? AND
                    p.id = e.id_pessoa
                    """;
                    try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1, String.valueOf(novoSexo));
                            stm.setString(2, cpf);
                            int linhasalteradas = stm.executeUpdate();
                            if(linhasalteradas == 1){
                                empregado.setSexo(novoSexo);
                                System.out.println("Sexo alterado com sucesso");
                            }else{
                            System.out.println("Cliente nao encontrado");
                            }
                        }catch(SQLException e){
                    System.out.println("Erro ao alterar sexo: " + e.getMessage());
                }
            }

                case 5 -> {
                    String novoCargo = ValidadorM.lerTextoObrigatorio(sc,"Digite o novo cargo do empregado: ");
                    String sql = """
                    UPDATE Empregado e
                    SET e.cargo = ?
                    FROM Pessoa p
                    WHERE p.cpf = ? AND
                    e.id_pessoa = p.id
                    """;
                    try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1, (novoCargo));
                            stm.setString(2, cpf);
                            int linhasalteradas = stm.executeUpdate();
                            if(linhasalteradas == 1){
                                empregado.setCargo(novoCargo);
                                System.out.println("Sexo alterado com sucesso");
                            }else{
                            System.out.println("Empregado nao encontrado");
                            }
                        }catch(SQLException e){
                    System.out.println("Erro ao alterar sexo: " + e.getMessage());
                }
                }

                case 6 -> {
                    String novoNome = ValidadorM.lerTextoSemNumero(
                        sc, "Digite o novo nome do empregado: "
                    );
                    String novoTelefone = ValidadorM.lerTelefone(
                            sc, "Digite o novo telefone do empregado: "
                        );
                    LocalDate novoNascimento = ValidadorM.lerData(
                            sc, "Digite a nova data de nascimento do empregado: "
                        );
                    char novoSexo = ValidadorM.lerSexo(
                            sc, "Digite o novo sexo do empregado: "
                        );
                    String novoCargo = ValidadorM.lerTextoSemNumero(sc,"Digite o novo cargo do empregado: ");
                    String sql = """
                    UPDATE Pessoa
                    SET nome = ?,
                    telefone = ?,
                    nascimento = ?,
                    sexo = ?
                    WHERE cpf = ?;
                    UPDATE Empregado e
                    SET cargo = ?
                    FROM Pessoa p
                    WHERE p.cpf = ? AND
                    e.id_pessoa = p.id
                    """;
                    try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1, (novoNome));
                            stm.setString(2, (novoTelefone));
                            stm.setDate(3, java.sql.Date.valueOf(novoNascimento));
                            stm.setString(4, String.valueOf(novoSexo));
                            stm.setString(5, (novoCargo));
                            stm.setString(6, cpf);
                            int linhasalteradas = stm.executeUpdate();
                            if(linhasalteradas == 1){
                                empregado.setNome(novoNome);
                                empregado.setTelefone(novoTelefone);
                                empregado.setNascimento(novoNascimento);
                                empregado.setSexo(novoSexo);
                                empregado.setCargo(novoCargo);
                                System.out.println("Dados alterados com sucesso");
                            }else{
                            System.out.println("Empregado nao encontrado");
                            }
                        }catch(SQLException e){
                    System.out.println("Erro ao alterar dadis: " + e.getMessage());
                }
                }

                case 7 -> System.out.println("Voltar");

                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private boolean semEmpregado() {

        for (EmpregadoM empregado : empregados.values()) {
            if (empregado.isAtivo()) {
                return false;
            }
        }

        System.out.println("Sem empregados cadastrados");
        return true;
    }

    public void reativarCadastro(Scanner sc) {

        boolean encontrou = false;

        for (EmpregadoM empregado : empregados.values()) {
            if (!empregado.isAtivo()) {
                System.out.println(empregado);
                encontrou = true;
            }
        }

        if (!encontrou) {
            System.out.println("Nao existem empregados inativos");
            return;
        }

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o cpf que deseja reativar: "
        );

        EmpregadoM empregado = empregados.get(cpf);

        if (empregado == null) {
            System.out.println("Nao existe esse CPF no sistema");
            return;
        }

        if (empregado.isAtivo()) {
            System.out.println("Empregado ja esta ativo");
            return;
        }
        String sql = """
        Update Pessoa p
        SET ativo = TRUE
        FROM Empregado e
        WHERE p.cpf = ? AND
        p.ativo = FALSE AND
        e.id_pessoa = p.id 
        """;

        try(Connection conexao = Utilidades.conectarBanco();
            PreparedStatement stm = conexao.prepareStatement(sql)){
                stm.setString(1, cpf);
                int linhasalteradas = stm.executeUpdate();

                if(linhasalteradas == 1){
                    empregado.ativar();
                    System.out.println("Empregado reativado com sucesso");
                }else{
                    System.out.println("Cliente nao encontrado ou ja esta ativo");
                }
            }catch(SQLException e){
                System.out.println("Erro ao reativar cliente " + e.getMessage());
            }
    }

    public void salvarDados(){
        List<String> linhas = empregados.values()
            .stream()
            .map(EmpregadoM::toCSV)
            .toList();

        Utilidades.salvarLinhas("Empregado.txt", linhas);
    }

    public void carregarDados() {
        empregados.clear();

        for (String linha : Utilidades.lerLinhas("Empregado.txt")) {
            EmpregadoM empregado = EmpregadoM.fromCSV(linha);
            empregados.put(empregado.getCPF(), empregado);
        }
    }
}
