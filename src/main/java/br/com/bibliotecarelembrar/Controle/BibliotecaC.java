
package br.com.bibliotecarelembrar.Controle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class BibliotecaC {

    private final Map<String, BibliotecaM> vetBiblioteca = new LinkedHashMap<>();

    public void cadastrarBiblioteca(Scanner sc) {

        String codigo = ValidadorM.lerTextoObrigatorio(sc, "Codigo da biblioteca: ");
        String chave = normalizarCodigo(codigo);

        if (vetBiblioteca.containsKey(chave)) {
            System.out.println("Codigo de biblioteca ja cadastrado");
            return;
        }

        String nome = ValidadorM.lerTextoObrigatorio(sc, "Nome da biblioteca: ");
        String endereco = ValidadorM.lerTextoObrigatorio(sc, "Endereco da biblioteca: ");
        String horario = ValidadorM.lerTextoObrigatorio(sc, "Horario de funcionamento: ");

        BibliotecaM novaBiblioteca = new BibliotecaM(codigo, nome, endereco, horario);
        
        String sql = """
            INSERT INTO Biblioteca(codigo,nome,endereco,horario_funcionamento)
            VALUES(?,?,?,?)
        """;

        try (Connection conexao = Utilidades.conectarBanco();
            PreparedStatement stm = conexao.prepareStatement(sql)) {
            stm.setString(1, codigo);
            stm.setString(2, nome);
            stm.setString(3, endereco);
            stm.setString(4, horario);
            stm.executeUpdate();
            vetBiblioteca.put(chave, novaBiblioteca);
            System.out.println("Biblioteca cadastrada com sucesso");
        } catch (SQLException e) {
            System.out.println("Erro ao inserir biblioteca no banco de dados: " + e.getMessage());
        }
    }

    public BibliotecaM buscarBibliotecaPorCodigo(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        return vetBiblioteca.get(normalizarCodigo(codigo));
    }

    public void listarBibliotecas() {
        String sql = """
        SELECT codigo, nome, endereco, horario_funcionamento FROM Biblioteca
        """;
        try(Connection conexao = Utilidades.conectarBanco();
            PreparedStatement stm = conexao.prepareStatement(sql);
            ResultSet result = stm.executeQuery()){
                boolean encontrou = false;
                while(result.next()){
                    encontrou = true;
                    System.out.println("Codigo: " + result.getString("codigo") + "Nome: " + result.getString("nome")
                    + "Endereco: " + result.getString("endereco") + "Horario de funcionamento: " + result.getString("horario_funcionamento"));
                }if(!encontrou){
                    System.out.println("Nenhuma biblioteca cadastrada");
                }
            }catch(SQLException e){
            System.out.println("Erro ao consultar cliente " + e.getMessage());
        }
    }

    public void consultarBiblioteca(Scanner sc) {
        String codigo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o codigo da biblioteca: "
        );
        String sql = """
        SELECT codigo, nome, endereco, horario_funcionamento FROM Biblioteca WHERE codigo = ?
        """;
        try(Connection conexao = Utilidades.conectarBanco();
            PreparedStatement stm = conexao.prepareStatement(sql)){
                stm.setString(1, codigo);
                try(ResultSet result = stm.executeQuery()){
                    if(result.next()){
                        System.out.println("Codigo: " + result.getString("codigo") + "Nome: " + result.getString("nome")
                        + "Endereco: " + result.getString("endereco") + "Horario de funcionamento: " + result.getString("horario_funcionamento"));
                    }else{
                        System.out.println("Biblioteca nao encontrada");
                    }
                }
            }catch(SQLException e){
            System.out.println("Erro ao consultar biblioteca " + e.getMessage());
        }
    }

    public void atualizarDadosBiblioteca(Scanner sc) {

        if (vetBiblioteca.isEmpty()) {
            System.out.println("Sem vetBiblioteca cadastradas");
            return;
        }

        String codigo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o codigo da biblioteca que deseja atualizar: "
        );

        BibliotecaM biblioteca = buscarBibliotecaPorCodigo(codigo);

        if (biblioteca == null) {
            System.out.println("Biblioteca nao encontrada");
            return;
        }

        int opcao = 0;

        while (opcao != 5) {

            System.out.println("1 - Atualizar nome da biblioteca");
            System.out.println("2 - Atualizar endereco da biblioteca");
            System.out.println("3 - Atualizar horario de funcionamento");
            System.out.println("4 - Atualizar todos os dados da biblioteca");
            System.out.println("5 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {
                case 1 -> {
                    String novoNome = ValidadorM.lerTextoObrigatorio(sc, "Digite o novo nome: ");
                    String sql = "UPDATE Biblioteca SET nome = ? WHERE codigo = ?";
                    try (Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1,novoNome);
                            stm.setString(2,codigo);
                            int linhasafetadas = stm.executeUpdate();
                            if(linhasafetadas == 1){
                                biblioteca.setNome(novoNome);
                                System.out.println("Alteracao feita com sucesso");
                            }else{
                                System.out.println("Erro ao atualizar o nome da biblioteca");
                            }
                        }catch(SQLException e){
                            System.out.println("Erro ao atualizar o nome da biblioteca: " + e.getMessage());
                        }
                }

                case 2 -> {
                    String novoEndereco = ValidadorM.lerTextoObrigatorio(sc, "Digite o novo endereco: ");
                    String sql = "UPDATE Biblioteca SET endereco = ? WHERE codigo = ?";
                    try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1, novoEndereco);
                            stm.setString(2,codigo);
                            int linhasafetadas = stm.executeUpdate();
                            if(linhasafetadas == 1){
                                biblioteca.setEndereco(novoEndereco);
                                System.out.println("Alteracao feita com sucesso");
                            }else{
                                System.out.println("Erro ao atualizar o endereco da biblioteca");
                            }
                        }catch(SQLException e){
                            System.out.println("Erro ao atualizar o endereco da biblioteca: " + e.getMessage());
                        }
                }

                case 3 -> {
                    String novoHorario = ValidadorM.lerTextoObrigatorio(sc, "Digite o novo horario de funcionamento: ");
                    String sql = "UPDATE Biblioteca SET horario_funcionamento = ? WHERE codigo = ?";
                    try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1, novoHorario);
                            stm.setString(2,codigo);
                            int linhasafetadas = stm.executeUpdate();
                            if(linhasafetadas == 1){
                                biblioteca.setHorarioFuncionamento(novoHorario);
                                System.out.println("Alteracao feita com sucesso");
                            }else{
                                System.out.println("Erro ao atualizar o horario de funcionamento da biblioteca");
                            }
                        }catch(SQLException e){
                            System.out.println("Erro ao atualizar o horario de funcionamento da biblioteca: " + e.getMessage());
                        }
                }

                case 4 -> {
                    String novoNome = ValidadorM.lerTextoObrigatorio(sc, "Digite o novo nome: ");
                    String novoEndereco = ValidadorM.lerTextoObrigatorio(sc, "Digite o novo endereco: ");
                    String novoHorario = ValidadorM.lerTextoObrigatorio(sc, "Digite o novo horario de funcionamento: ");
                    String sql = "UPDATE Biblioteca SET nome = ?, endereco = ?, horario_funcionamento = ? WHERE codigo = ?";
                    try(Connection conexao = Utilidades.conectarBanco();
                        PreparedStatement stm = conexao.prepareStatement(sql)){
                            stm.setString(1, novoNome);
                            stm.setString(2, novoEndereco);
                            stm.setString(3, novoHorario);
                            stm.setString(4,codigo);
                            int linhasafetadas = stm.executeUpdate();
                            if(linhasafetadas == 1){
                                biblioteca.setNome(novoNome);
                                biblioteca.setEndereco(novoEndereco);
                                biblioteca.setHorarioFuncionamento(novoHorario);
                                System.out.println("Alteracao feita com sucesso");
                            }else{
                                System.out.println("Erro ao atualizar os dados da biblioteca");
                            }
                        }catch(SQLException e){
                            System.out.println("Erro ao atualizar os dados da biblioteca: " + e.getMessage());
                        }
                }

                case 5 -> System.out.println("Voltando...");

                default -> System.out.println("Opcao invalida");
            }
        }
    }

    public List<BibliotecaM> getvetBiblioteca() {
        return List.copyOf(vetBiblioteca.values());
    }

    private String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase();
    }

    public void salvarDados(){
        List<String> linhas = vetBiblioteca.values()
            .stream()
            .map(BibliotecaM::toCSV)
            .toList();
        
            Utilidades.salvarLinhas("Biblioteca.txt", linhas);
    }

        public void carregarDados() {
        vetBiblioteca.clear();

        for (String linha : Utilidades.lerLinhas("Biblioteca.txt")) {
            BibliotecaM biblioteca = BibliotecaM.fromCSV(linha);
            vetBiblioteca.put(normalizarCodigo(biblioteca.getCodigo()), biblioteca);
        }
    }
}
