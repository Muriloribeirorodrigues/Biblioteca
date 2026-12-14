package br.com.bibliotecarelembrar.Controle;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Utilidades {

    private static final String PASTA_DADOS = "dados/";
    

    public static void salvarLinhas(String nomeArquivo, List<String> linhas) {
        File arquivo = new File(PASTA_DADOS + nomeArquivo);
        if (arquivo.getParentFile() != null) {
            arquivo.getParentFile().mkdirs();
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(nomeArquivo, false))) {
            for (String linha : linhas) {
                writer.println(linha);
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar o arquivo " + nomeArquivo + ": " + e.getMessage());
        }
    }

    public static List<String> lerLinhas(String nomeArquivo) {
        List<String> linhas = new ArrayList<>();
        File arquivo = new File(PASTA_DADOS + nomeArquivo);

        if (!arquivo.exists()) {
            return linhas;
        }

        try (Scanner leitor = new Scanner(arquivo)) {
            while (leitor.hasNextLine()) {
                String linha = leitor.nextLine();
                if (!linha.isBlank()) {
                    linhas.add(linha);
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo " + nomeArquivo + ": " + e.getMessage());
        }

        return linhas;
    }
}
