package br.com.bibliotecarelembrar.Menus;

import java.util.Scanner;

import br.com.bibliotecarelembrar.Controle.BibliotecaC;
import br.com.bibliotecarelembrar.Controle.ClienteC;
import br.com.bibliotecarelembrar.Controle.EmpregadoC;
import br.com.bibliotecarelembrar.Controle.EmprestimoC;
import br.com.bibliotecarelembrar.Controle.ExemplarC;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class MenuEmprestimos {

    private static void executar(Runnable acao) {
        acao.run();
    }
    
    public static void menuEmprestimos(
        Scanner sc,
        BibliotecaC bibliotecas,
        ExemplarC exemplares,
        EmpregadoC empregados,
        ClienteC clientes,
        EmprestimoC emprestimos
    ) {

        int opcao = 0;

        while (opcao != 5) {

            System.out.println("\n===== EMPRESTIMOS =====");
            System.out.println("1 - Emprestar exemplar");
            System.out.println("2 - Devolver exemplar");
            System.out.println("3 - Listar emprestimos");
            System.out.println("4 - Consultar emprestimos por CPF");
            System.out.println("5 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> executar(
                    () -> emprestimos.emprestarLivro(
                        bibliotecas, exemplares, empregados, clientes, sc
                    )
                );

                case 2 -> executar(
                    () -> emprestimos.devolverLivro(
                        bibliotecas, exemplares, clientes, sc
                    )
                );

                case 3 -> executar(
                    () -> emprestimos.listarEmprestimos(sc)
                );

                case 4 -> executar(
                    () -> emprestimos.consultarEmprestimoPorCPF(sc)
                );

                case 5 -> System.out.println("Voltando ao menu principal...");

                default -> System.out.println("Opcao invalida");
            }
        }
    }
}
