package br.com.bibliotecarelembrar;

import java.util.Scanner;

import br.com.bibliotecarelembrar.Controle.BibliotecaC;
import br.com.bibliotecarelembrar.Controle.ClienteC;
import br.com.bibliotecarelembrar.Controle.EmpregadoC;
import br.com.bibliotecarelembrar.Controle.EmprestimoC;
import br.com.bibliotecarelembrar.Controle.ExemplarC;
import br.com.bibliotecarelembrar.Controle.ObraC;
import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        BibliotecaC bibliotecas = new BibliotecaC();
        ObraC obras = new ObraC();
        ExemplarC exemplares = new ExemplarC();
        EmpregadoC empregados = new EmpregadoC();
        ClienteC clientes = new ClienteC();
        EmprestimoC emprestimos = new EmprestimoC();

        int opcao = 0;

        while (opcao != 8) {

            System.out.println("1 - Menu bibliotecas");
            System.out.println("2 - Menu catalogo");
            System.out.println("3 - Menu empregado");
            System.out.println("4 - Menu cliente");
            System.out.println("5 - Menu emprestimos");
            System.out.println("6 - Carregar dados");
            System.out.println("7 - Carregar dados antigos");
            System.out.println("8 - Sair");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {
                case 1 -> executar(() -> menuBibliotecas(sc, bibliotecas));
                case 2 -> executar(
                    () -> menuCatalogo(sc, bibliotecas, obras, exemplares, emprestimos)
                );
                case 3 -> executar(() -> menuEmpregado(sc, empregados, emprestimos));
                case 4 -> executar(() -> menuCliente(sc, clientes, emprestimos));
                case 5 -> executar(
                    () -> menuEmprestimos(
                        sc, bibliotecas, exemplares, empregados, clientes, emprestimos
                    )
                );
                case 6 ->{
                    bibliotecas.salvarDados();
                    obras.salvarDados();
                    clientes.salvarDados();
                    empregados.salvarDados();
                    exemplares.salvarDados();
                    emprestimos.salvarDados();

                    System.out.println("Dados salvos com sucesso");
                }
                case 7 ->{
                    bibliotecas.carregarDados();
                    obras.carregarDados();
                    clientes.carregarDados();
                    empregados.carregarDados();
                    exemplares.carregarDados(obras, bibliotecas);
                    emprestimos.carregarDados(clientes, empregados, bibliotecas, exemplares);
                }
                case 8 -> System.out.println("Saindo do programa");
                default -> System.out.println("Opcao invalida");
            }
        }

        sc.close();
    }

    private static void menuBibliotecas(Scanner sc, BibliotecaC bibliotecas) {

        int opcao = 0;
        while (opcao != 5) {

            System.out.println("1 - Cadastrar biblioteca");
            System.out.println("2 - Listar bibliotecas");
            System.out.println("3 - Buscar biblioteca por codigo");
            System.out.println("4 - Atualizar dados da biblioteca");
            System.out.println("5 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");
            switch (opcao) {
                case 1 -> executar(() -> bibliotecas.cadastrarBiblioteca(sc));
                case 2 -> executar(bibliotecas::listarBibliotecas);
                case 3 -> executar(() -> bibliotecas.consultarBiblioteca(sc));
                case 4 -> executar(() -> bibliotecas.atualizarDadosBiblioteca(sc));
                case 5 -> System.out.println("Voltando ao menu principal...");
                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private static void menuCatalogo(
        Scanner sc,
        BibliotecaC bibliotecas,
        ObraC obras,
        ExemplarC exemplares,
        EmprestimoC emprestimos
    ) {

        int opcao = 0;
        while (opcao != 3) {

            System.out.println("1 - Gerenciar obras");
            System.out.println("2 - Gerenciar exemplares");
            System.out.println("3 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");
            switch (opcao) {
                case 1 -> executar(() -> menuObras(sc, obras, exemplares, emprestimos));
                case 2 -> executar(() -> menuExemplares(sc, bibliotecas, obras, exemplares, emprestimos));
                case 3 -> System.out.println("Voltando ao menu principal...");
                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private static void menuObras(
        Scanner sc,
        ObraC obras,
        ExemplarC exemplares,
        EmprestimoC emprestimos
    ) {

        int opcao = 0;
        while (opcao != 7) {

            System.out.println("1 - Cadastrar obra");
            System.out.println("2 - Listar obras");
            System.out.println("3 - Buscar obra por ISBN");
            System.out.println("4 - Remover obra");
            System.out.println("5 - Atualizar dados da obra");
            System.out.println("6 - Listar obras por genero ou autor");
            System.out.println("7 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");
            switch (opcao) {
                case 1 -> executar(() -> obras.cadastrarObra(sc));
                case 2 -> executar(obras::listarObras);
                case 3 -> executar(() -> obras.buscarObra(sc));
                case 4 -> executar(() -> obras.removerObra(sc, emprestimos, exemplares));
                case 5 -> executar(() -> obras.atualizarDadosObra(sc, emprestimos));
                case 6 -> executar(() -> obras.listarObraPor(sc));
                case 7 -> System.out.println("Voltando...");
                default -> System.out.println("Opcao invalida");
            }

            if (opcao == 7) {
                return;
            }
        }
    }

    private static void menuExemplares(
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

            System.out.println("Biblioteca selecionada: " + biblioteca.getNome());
            System.out.println("1 - Cadastrar exemplar");
            System.out.println("2 - Listar exemplares");
            System.out.println("3 - Buscar exemplar por tombo");
            System.out.println("4 - Atualizar localizacao do exemplar");
            System.out.println("5 - Retirar exemplar de circulacao");
            System.out.println("6 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");
            switch (opcao) {
                case 1 -> executar(() -> exemplares.cadastrarExemplar(sc, biblioteca, obras));
                case 2 -> executar(() -> exemplares.listarExemplares(biblioteca));
                case 3 -> executar(() -> exemplares.buscarExemplar(sc, biblioteca));
                case 4 -> executar(() -> exemplares.atualizarLocalizacaoExemplar(sc, biblioteca));
                case 5 -> executar(() -> exemplares.retirarExemplar(sc, biblioteca, emprestimos));
                case 6 -> System.out.println("Voltando...");
                default -> System.out.println("Opcao invalida");
            }
            if (opcao == 6) {
                return;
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
                case 1 -> executar(() -> empregados.cadastrarEmpregado(sc));
                case 2 -> executar(empregados::listarEmpregado);
                case 3 -> executar(() -> empregados.buscarEmpregado(sc));
                case 4 -> executar(() -> empregados.removeEmpregado(sc, emprestimos));
                case 5 -> executar(() -> empregados.atualizarDadosEmpregado(sc));
                case 6 -> executar(() -> empregados.reativarCadastro(sc));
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
                case 1 -> executar(() -> clientes.cadastrarCliente(sc));
                case 2 -> executar(clientes::listarClientes);
                case 3 -> executar(() -> clientes.buscarClientePorCPF(sc));
                case 4 -> executar(() -> clientes.removerClientePorCPF(sc, emprestimos));
                case 5 -> executar(() -> clientes.atualizarDadosCliente(sc));
                case 6 -> executar(() -> clientes.reativarCadastro(sc));
                case 7 -> System.out.println("Voltando ao menu principal...");
                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private static void menuEmprestimos(
        Scanner sc,
        BibliotecaC bibliotecas,
        ExemplarC exemplares,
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
                        bibliotecas, exemplares, empregados, clientes, sc
                    )
                );
                case 2 -> executar(
                    () -> emprestimos.devolverLivro(
                        bibliotecas, exemplares, clientes, sc
                    )
                );
                case 3 -> executar(() -> emprestimos.listarEmprestimos(sc));
                case 4 -> executar(() -> emprestimos.consultarEmprestimoPorCPF(sc));
                case 5 -> System.out.println("Voltando ao menu principal...");
                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private static BibliotecaM selecionarBiblioteca(
        Scanner sc,
        BibliotecaC bibliotecas
    ) {

        if (bibliotecas.getbibliotecas().isEmpty()) {
            System.out.println("Nenhuma biblioteca cadastrada");
            return null;
        }

        bibliotecas.listarBibliotecas();
        String codigo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o codigo da biblioteca que deseja acessar: "
        );

        BibliotecaM biblioteca = bibliotecas.buscarBibliotecaPorCodigo(codigo);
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
