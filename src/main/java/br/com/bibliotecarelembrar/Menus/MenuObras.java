package br.com.bibliotecarelembrar.Menus;

import java.util.Scanner;

import br.com.bibliotecarelembrar.Controle.EmprestimoC;
import br.com.bibliotecarelembrar.Controle.ExemplarC;
import br.com.bibliotecarelembrar.Controle.ObraC;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class MenuObras {

    private static void executar(Runnable acao) {
        acao.run();
    }

    public static void menuObras(
        Scanner sc,
        ObraC obras,
        ExemplarC exemplares,
        EmprestimoC emprestimos
    ) {

        int opcao = 0;

        while (opcao != 7) {

            System.out.println("\n===== OBRAS =====");
            System.out.println("1 - Cadastrar obra");
            System.out.println("2 - Listar obras");
            System.out.println("3 - Buscar obra por ISBN");
            System.out.println("4 - Remover obra");
            System.out.println("5 - Atualizar dados da obra");
            System.out.println("6 - Listar obras por genero ou autor");
            System.out.println("7 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> executar(
                    () -> obras.cadastrarObra(sc)
                );

                case 2 -> executar(
                    obras::listarObras
                );

                case 3 -> executar(
                    () -> obras.buscarObra(sc)
                );

                case 4 -> executar(
                    () -> obras.removerObra(sc, emprestimos, exemplares)
                );

                case 5 -> executar(
                    () -> obras.atualizarDadosObra(sc, emprestimos)
                );

                case 6 -> executar(
                    () -> obras.listarObraPor(sc)
                );

                case 7 -> System.out.println("Voltando...");

                default -> System.out.println("Opcao invalida");
            }
        }
    }
}
