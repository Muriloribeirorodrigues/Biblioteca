package br.com.bibliotecarelembrar.Menus;

import java.util.Scanner;

import br.com.bibliotecarelembrar.Controle.ClienteC;
import br.com.bibliotecarelembrar.Controle.EmprestimoC;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class MenuClientes {

    private static void executar(Runnable acao) {
        acao.run();
    }
    
    public static void menuCliente(
        Scanner sc,
        ClienteC clientes,
        EmprestimoC emprestimos
    ) {

        int opcao = 0;

        while (opcao != 7) {

            System.out.println("\n===== CLIENTES =====");
            System.out.println("1 - Cadastrar cliente");
            System.out.println("2 - Listar clientes");
            System.out.println("3 - Buscar cliente");
            System.out.println("4 - Remover cliente");
            System.out.println("5 - Atualizar dados do cliente");
            System.out.println("6 - Reativar cadastro");
            System.out.println("7 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> executar(
                    () -> clientes.cadastrarCliente(sc)
                );

                case 2 -> executar(
                    clientes::listarClientes
                );

                case 3 -> executar(
                    () -> clientes.buscarClientePorCPF(sc)
                );

                case 4 -> executar(
                    () -> clientes.removerClientePorCPF(sc, emprestimos)
                );

                case 5 -> executar(
                    () -> clientes.atualizarDadosCliente(sc)
                );

                case 6 -> executar(
                    () -> clientes.reativarCadastro(sc)
                );

                case 7 -> System.out.println("Voltando ao menu principal...");

                default -> System.out.println("Opcao invalida");
            }
        }
    }
}
