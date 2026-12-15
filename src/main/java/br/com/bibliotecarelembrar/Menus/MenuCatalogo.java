package br.com.bibliotecarelembrar.Menus;

import java.util.Scanner;

import br.com.bibliotecarelembrar.Controle.BibliotecaC;
import br.com.bibliotecarelembrar.Controle.EmprestimoC;
import br.com.bibliotecarelembrar.Controle.ExemplarC;
import br.com.bibliotecarelembrar.Controle.ObraC;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class MenuCatalogo {

    private static void executar(Runnable acao) {
        acao.run();
    }

    public static void menuCatalogo(
        Scanner sc,
        BibliotecaC bibliotecas,
        ObraC obras,
        ExemplarC exemplares,
        EmprestimoC emprestimos
    ) {

        int opcao = 0;

        while (opcao != 3) {

            System.out.println("\n===== CATALOGO =====");
            System.out.println("1 - Gerenciar obras");
            System.out.println("2 - Gerenciar exemplares");
            System.out.println("3 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> executar(
                    () -> MenuObras.menuObras(sc, obras, exemplares, emprestimos)
                );

                case 2 -> executar(
                    () -> MenuExemplares.menuExemplares(
                        sc, bibliotecas, obras, exemplares, emprestimos
                    )
                );

                case 3 -> System.out.println("Voltando ao menu principal...");

                default -> System.out.println("Opcao invalida");
            }
        }
    }

}
