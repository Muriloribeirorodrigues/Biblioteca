package br.com.bibliotecarelembrar.Menus;

import java.util.Scanner;

import br.com.bibliotecarelembrar.Controle.EmpregadoC;
import br.com.bibliotecarelembrar.Controle.EmprestimoC;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class MenuEmpregados {

    private static void executar(Runnable acao) {
        acao.run();
    }

    public static void menuEmpregado(
        Scanner sc,
        EmpregadoC empregados,
        EmprestimoC emprestimos
    ) {

        int opcao = 0;

        while (opcao != 7) {

            System.out.println("\n===== EMPREGADOS =====");
            System.out.println("1 - Cadastrar empregado");
            System.out.println("2 - Listar empregados");
            System.out.println("3 - Buscar empregado");
            System.out.println("4 - Remover empregado");
            System.out.println("5 - Atualizar dados do empregado");
            System.out.println("6 - Reativar cadastro");
            System.out.println("7 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> executar(
                    () -> empregados.cadastrarEmpregado(sc)
                );

                case 2 -> executar(
                    empregados::listarEmpregado
                );

                case 3 -> executar(
                    () -> empregados.buscarEmpregado(sc)
                );

                case 4 -> executar(
                    () -> empregados.removeEmpregado(sc, emprestimos)
                );

                case 5 -> executar(
                    () -> empregados.atualizarDadosEmpregado(sc)
                );

                case 6 -> executar(
                    () -> empregados.reativarCadastro(sc)
                );

                case 7 -> System.out.println("Voltando ao menu principal...");

                default -> System.out.println("Opcao invalida");
            }
        }
    }
}
