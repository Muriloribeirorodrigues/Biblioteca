package br.com.bibliotecarelembrar.Menus;

import java.util.Scanner;

import br.com.bibliotecarelembrar.Controle.BibliotecaC;
import br.com.bibliotecarelembrar.Controle.EmprestimoC;
import br.com.bibliotecarelembrar.Controle.ExemplarC;
import br.com.bibliotecarelembrar.Controle.ObraC;
import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class MenuExemplares {

    private static void executar(Runnable acao) {
        acao.run();
    }

    public static void menuExemplares(
        Scanner sc,
        BibliotecaC bibliotecas,
        ObraC obras,
        ExemplarC exemplares,
        EmprestimoC emprestimos
    ) {

        BibliotecaM biblioteca = selecionarBiblioteca(sc, bibliotecas);

        if (biblioteca == null) {
            return;
        }

        int opcao = 0;

        while (opcao != 6) {

            System.out.println("\n===== EXEMPLARES =====");
            System.out.println(
                "Biblioteca selecionada: " + biblioteca.getNome()
            );

            System.out.println("1 - Cadastrar exemplar");
            System.out.println("2 - Listar exemplares");
            System.out.println("3 - Buscar exemplar por tombo");
            System.out.println("4 - Atualizar localizacao do exemplar");
            System.out.println("5 - Retirar exemplar de circulacao");
            System.out.println("6 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> executar(
                    () -> exemplares.cadastrarExemplar(sc, biblioteca, obras)
                );

                case 2 -> executar(
                    () -> exemplares.listarExemplares(biblioteca)
                );

                case 3 -> executar(
                    () -> exemplares.buscarExemplar(sc, biblioteca)
                );

                case 4 -> executar(
                    () -> exemplares.atualizarLocalizacaoExemplar(
                        sc, biblioteca
                    )
                );

                case 5 -> executar(
                    () -> exemplares.retirarExemplar(
                        sc, biblioteca, emprestimos
                    )
                );

                case 6 -> System.out.println("Voltando...");

                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private static BibliotecaM selecionarBiblioteca(
        Scanner sc,
        BibliotecaC bibliotecas
    ) {

        if (bibliotecas.getvetBiblioteca().isEmpty()) {
            System.out.println("Nenhuma biblioteca cadastrada");
            return null;
        }

        bibliotecas.listarBibliotecas();

        String codigo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o codigo da biblioteca que deseja acessar: "
        );

        BibliotecaM biblioteca =
            bibliotecas.buscarBibliotecaPorCodigo(codigo);

        if (biblioteca == null) {
            System.out.println("Biblioteca nao encontrada");
            return null;
        }

        return biblioteca;
    }
}
