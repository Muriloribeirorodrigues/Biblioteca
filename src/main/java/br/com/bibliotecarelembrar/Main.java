
package br.com.bibliotecarelembrar;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

import br.com.bibliotecarelembrar.Controle.BibliotecaC;
import br.com.bibliotecarelembrar.Controle.ClienteC;
import br.com.bibliotecarelembrar.Controle.EmpregadoC;
import br.com.bibliotecarelembrar.Controle.EmprestimoC;
import br.com.bibliotecarelembrar.Controle.ExemplarC;
import br.com.bibliotecarelembrar.Controle.ObraC;
import static br.com.bibliotecarelembrar.Controle.Utilidades.executar;
import br.com.bibliotecarelembrar.Menus.MenuBibliotecas;
import br.com.bibliotecarelembrar.Menus.MenuCatalogo;
import br.com.bibliotecarelembrar.Menus.MenuClientes;
import br.com.bibliotecarelembrar.Menus.MenuEmpregados;
import br.com.bibliotecarelembrar.Menus.MenuEmprestimos;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class Main {
    public static void main(String[] args) {

        try{
            Connection conexao = DriverManager.getConnection("jdbc:postgresql://localhost:5432/biblioteca",
            "postgres", "ucdb");
            if( conexao!= null){
                System.out.println("Banco de dados conectado com sucesso");
                Statement stm = conexao.createStatement();
            } else{
                System.out.println("Conexao falhou");
            }
        }catch(SQLException e) {
            e.printStackTrace();
        }

        Scanner sc = new Scanner(System.in);

        BibliotecaC bibliotecas = new BibliotecaC();
        ObraC obras = new ObraC();
        ExemplarC exemplares = new ExemplarC();
        EmpregadoC empregados = new EmpregadoC();
        ClienteC clientes = new ClienteC();
        EmprestimoC emprestimos = new EmprestimoC();

        int opcao = 0;

        while (opcao != 8) {

            System.out.println("\n===== SISTEMA DE BIBLIOTECA =====");
            System.out.println("1 - Menu bibliotecas");
            System.out.println("2 - Menu catalogo");
            System.out.println("3 - Menu empregado");
            System.out.println("4 - Menu cliente");
            System.out.println("5 - Menu emprestimos");
            System.out.println("6 - Salvar dados");
            System.out.println("7 - Carregar dados");
            System.out.println("8 - Sair");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> executar(() -> MenuBibliotecas.menuBibliotecas(sc, bibliotecas));

                case 2 -> executar(() -> MenuCatalogo.menuCatalogo(sc, bibliotecas, obras, exemplares, emprestimos));

                case 3 -> executar(() -> MenuEmpregados.menuEmpregado(sc, empregados, emprestimos));

                case 4 -> executar(() -> MenuClientes.menuCliente(sc, clientes, emprestimos));

                case 5 -> executar(() -> MenuEmprestimos.menuEmprestimos(
                    sc, bibliotecas, exemplares,empregados, clientes, emprestimos)
                );

                case 6 -> executar(() -> {salvarDados(
                    bibliotecas, obras, clientes,empregados, exemplares, emprestimos);

                    System.out.println("Dados salvos com sucesso!");
                });

                case 7 -> executar(() -> {
                    carregarDados(bibliotecas, obras, clientes,empregados, exemplares, emprestimos
                    );

                    System.out.println("Dados carregados com sucesso!");
                });

                case 8 -> System.out.println("Saindo do programa...");

                default -> System.out.println("Opcao invalida");
            }
        }

        sc.close();
    }

    private static void salvarDados(
        BibliotecaC bibliotecas,
        ObraC obras,
        ClienteC clientes,
        EmpregadoC empregados,
        ExemplarC exemplares,
        EmprestimoC emprestimos
    ) {

        bibliotecas.salvarDados();
        obras.salvarDados();
        clientes.salvarDados();
        empregados.salvarDados();
        exemplares.salvarDados();
        emprestimos.salvarDados();
    }

    private static void carregarDados(
        BibliotecaC bibliotecas,
        ObraC obras,
        ClienteC clientes,
        EmpregadoC empregados,
        ExemplarC exemplares,
        EmprestimoC emprestimos
    ) {

        bibliotecas.carregarDados();
        obras.carregarDados();
        clientes.carregarDados();
        empregados.carregarDados();
        exemplares.carregarDados(obras, bibliotecas);
        emprestimos.carregarDados(clientes, empregados, bibliotecas, exemplares);
    }
}
