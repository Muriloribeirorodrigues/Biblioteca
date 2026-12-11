package br.com.bibliotecarelembrar;

import java.util.Scanner;

import br.com.bibliotecarelembrar.Controle.BibliotecaC;
import br.com.bibliotecarelembrar.Controle.CatalogoC;
import br.com.bibliotecarelembrar.Controle.ClienteC;
import br.com.bibliotecarelembrar.Controle.EmpregadoC;
import br.com.bibliotecarelembrar.Controle.EmprestimoC;
import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        BibliotecaC bibliotecas = new BibliotecaC();
        CatalogoC catalogo = new CatalogoC();
        EmpregadoC empregados = new EmpregadoC();
        ClienteC clientes = new ClienteC();
        EmprestimoC emprestimos = new EmprestimoC();

        int opcao = 0;

        while (opcao != 6) {

            System.out.println("1 - Menu bibliotecas");
            System.out.println("2 - Menu catalogo");
            System.out.println("3 - Menu empregado");
            System.out.println("4 - Menu cliente");
            System.out.println("5 - Menu emprestimos");
            System.out.println("6 - Sair");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> executar(
                    () -> menuBibliotecas(sc, bibliotecas)
                );

                case 2 -> executar(
                    () -> menuCatalogo(sc, bibliotecas, catalogo, emprestimos)
                );

                case 3 -> executar(
                    () -> menuEmpregado(sc, empregados, emprestimos)
                );

                case 4 -> executar(
                    () -> menuCliente(sc, clientes, emprestimos)
                );

                case 5 -> executar(
                    () -> menuEmprestimos(
                        sc, bibliotecas, catalogo,
                        empregados, clientes, emprestimos
                    )
                );

                case 6 -> System.out.println("Saindo do programa");

                default -> System.out.println("Opcao invalida");
            }
        }

        sc.close();
    }

    private static void menuBibliotecas(
        Scanner sc,
        BibliotecaC bibliotecas
    ) {

        int opcao = 0;

        while (opcao != 5) {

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

    private static void menuCatalogo(
        Scanner sc,
        BibliotecaC bibliotecas,
        CatalogoC catalogo,
        EmprestimoC emprestimos
    ) {

        BibliotecaM biblioteca = selecionarBiblioteca(sc, bibliotecas);

        if (biblioteca == null) {
            return;
        }

        int opcao = 0;

        while (opcao != 12) {

            System.out.println("Biblioteca selecionada: " + biblioteca.getNome());
            System.out.println("1 - Cadastrar obra");
            System.out.println("2 - Listar obras");
            System.out.println("3 - Buscar obra por ISBN");
            System.out.println("4 - Remover obra");
            System.out.println("5 - Atualizar dados da obra");
            System.out.println("6 - Cadastrar exemplar");
            System.out.println("7 - Listar exemplares");
            System.out.println("8 - Buscar exemplar por tombo");
            System.out.println("9 - Atualizar localizacao do exemplar");
            System.out.println("10 - Retirar exemplar de circulacao");
            System.out.println("11 - Listar obras por genero ou autor");
            System.out.println("12 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> executar(
                    () -> catalogo.cadastrarObra(sc, biblioteca)
                );

                case 2 -> executar(
                    () -> catalogo.listarObras(biblioteca)
                );

                case 3 -> executar(
                    () -> catalogo.buscarObra(sc, biblioteca)
                );

                case 4 -> executar(
                    () -> catalogo.removerObra(sc, biblioteca, emprestimos)
                );

                case 5 -> executar(
                    () -> catalogo.atualizarDadosObra(sc, biblioteca, emprestimos)
                );

                case 6 -> executar(
                    () -> catalogo.cadastrarExemplar(sc, biblioteca)
                );

                case 7 -> executar(
                    () -> catalogo.listarExemplares(biblioteca)
                );

                case 8 -> executar(
                    () -> catalogo.buscarExemplar(sc, biblioteca)
                );

                case 9 -> executar(
                    () -> catalogo.atualizarLocalizacaoExemplar(sc, biblioteca)
                );

                case 10 -> executar(
                    () -> catalogo.retirarExemplar(sc, biblioteca, emprestimos)
                );

                case 11 -> executar(
                    () -> catalogo.listarObraPor(sc, biblioteca)
                );

                case 12 -> System.out.println("Voltando ao menu principal...");

                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private static void menuEmpregado(
        Scanner sc,
        EmpregadoC empregados,
        EmprestimoC emprestimos
    ) {

        int opcao = 0;

        while (opcao != 7) {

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

    private static void menuCliente(
        Scanner sc,
        ClienteC clientes,
        EmprestimoC emprestimos
    ) {

        int opcao = 0;

        while (opcao != 7) {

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

    private static void menuEmprestimos(
        Scanner sc,
        BibliotecaC bibliotecas,
        CatalogoC catalogo,
        EmpregadoC empregados,
        ClienteC clientes,
        EmprestimoC emprestimos
    ) {

        int opcao = 0;

        while (opcao != 5) {

            System.out.println("1 - Emprestar exemplar");
            System.out.println("2 - Devolver exemplar");
            System.out.println("3 - Listar emprestimos");
            System.out.println("4 - Consultar emprestimos por CPF");
            System.out.println("5 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> executar(
                    () -> emprestimos.emprestarLivro(
                        bibliotecas, catalogo, empregados, clientes, sc
                    )
                );

                case 2 -> executar(
                    () -> emprestimos.devolverLivro(bibliotecas, sc)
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

    private static BibliotecaM selecionarBiblioteca(
        Scanner sc,
        BibliotecaC bibliotecas
    ) {

        if (bibliotecas.getVetBiblioteca().isEmpty()) {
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

    private static void executar(Runnable acao) {

        try {
            acao.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}