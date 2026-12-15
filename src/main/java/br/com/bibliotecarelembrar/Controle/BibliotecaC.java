
package br.com.bibliotecarelembrar.Controle;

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

        vetBiblioteca.put(chave, novaBiblioteca);

        System.out.println("Biblioteca cadastrada com sucesso");
    }

    public BibliotecaM buscarBibliotecaPorCodigo(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        return vetBiblioteca.get(normalizarCodigo(codigo));
    }

    public void listarBibliotecas() {

        if (vetBiblioteca.isEmpty()) {
            System.out.println("Sem vetBiblioteca cadastradas");
            return;
        }

        for (BibliotecaM biblioteca : vetBiblioteca.values()) {
            System.out.println(biblioteca);
        }
    }

    public void consultarBiblioteca(Scanner sc) {

        if (vetBiblioteca.isEmpty()) {
            System.out.println("Sem vetBiblioteca cadastradas");
            return;
        }

        String codigo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o codigo da biblioteca: "
        );

        BibliotecaM biblioteca = buscarBibliotecaPorCodigo(codigo);

        if (biblioteca == null) {
            System.out.println("Biblioteca nao encontrada");
            return;
        }

        System.out.println(biblioteca);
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

        while (opcao != 4) {

            System.out.println("1 - Atualizar nome da biblioteca");
            System.out.println("2 - Atualizar endereco da biblioteca");
            System.out.println("3 - Atualizar horario de funcionamento");
            System.out.println("4 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {
                case 1 -> {
                    biblioteca.setNome(
                        ValidadorM.lerTextoObrigatorio(sc, "Digite o novo nome: ")
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 2 -> {
                    biblioteca.setEndereco(
                        ValidadorM.lerTextoObrigatorio(sc, "Digite o novo endereco: ")
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 3 -> {
                    biblioteca.setHorarioFuncionamento(
                        ValidadorM.lerTextoObrigatorio(sc, "Digite o novo horario: ")
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 4 -> System.out.println("Voltando...");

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
