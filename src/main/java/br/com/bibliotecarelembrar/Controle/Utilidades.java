package br.com.bibliotecarelembrar.Controle;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public final class Utilidades {

    private static final Path PASTA_DADOS = Path.of("dados");

    private Utilidades() {
    }

    public static void salvarLinhas(String nomeArquivo, List<String> linhas) {
        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            throw new IllegalArgumentException("Nome do arquivo invalido");
        }
        if (linhas == null) {
            throw new IllegalArgumentException("A lista de linhas nao pode ser nula");
        }

        Path arquivo = PASTA_DADOS.resolve(nomeArquivo);

        try {
            Files.createDirectories(PASTA_DADOS);
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(
                "Erro ao salvar o arquivo " + nomeArquivo, e
            );
        }
    }

    public static List<String> lerLinhas(String nomeArquivo) {
        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            throw new IllegalArgumentException("Nome do arquivo invalido");
        }

        Path arquivo = PASTA_DADOS.resolve(nomeArquivo);

        if (!Files.exists(arquivo)) {
            return List.of();
        }

        try {
            return Files.readAllLines(arquivo, StandardCharsets.UTF_8)
                .stream()
                .filter(linha -> !linha.isBlank())
                .toList();
        } catch (IOException e) {
            throw new IllegalStateException(
                "Erro ao ler o arquivo " + nomeArquivo, e
            );
        }
    }

    public static void executar(Runnable acao) {

        try {
            acao.run();

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public static void conectarBanco() {
        try (Connection conexao = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/biblioteca", "postgres", "ucdb");
            Statement stm = conexao.createStatement()) {
            System.out.println("Banco de dados conectado com sucesso");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

