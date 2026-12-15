package br.com.bibliotecarelembrar.Menus;

import java.util.Scanner;

import br.com.bibliotecarelembrar.Controle.BibliotecaC;
import static br.com.bibliotecarelembrar.Controle.Utilidades.executar;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class MenuBibliotecas {

    public static void menuBibliotecas(
        Scanner sc,
        BibliotecaC bibliotecas
    ) {

        int opcao = 0;

        while (opcao != 5) {

            System.out.println("\n===== BIBLIOTECAS =====");
            System.out.println("1 - Cadastrar biblioteca");
            System.out.println("2 - Listar bibliotecas");
            System.out.println("3 - Buscar biblioteca por codigo");
            System.out.println("4 - Atualizar dados da biblioteca");
            System.out.println("5 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> executar(
                    () -> bibliotecas.cadastrarBiblioteca(sc)
                );

                case 2 -> executar(
                    bibliotecas::listarBibliotecas
                );

                case 3 -> executar(
                    () -> bibliotecas.consultarBiblioteca(sc)
                );

                case 4 -> executar(
                    () -> bibliotecas.atualizarDadosBiblioteca(sc)
                );

                case 5 -> System.out.println("Voltando ao menu principal...");

                default -> System.out.println("Opcao invalida");
            }
        }
    }
}
