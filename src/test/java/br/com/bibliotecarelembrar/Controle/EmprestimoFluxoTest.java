package br.com.bibliotecarelembrar.Controle;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.EmprestimoM;
import br.com.bibliotecarelembrar.Modelo.ExemplarM;

class EmprestimoFluxoTest {

    private ClienteC clientes;
    private EmpregadoC empregados;
    private BibliotecaC bibliotecas;
    private CatalogoC catalogo;
    private EmprestimoC emprestimos;

    private BibliotecaM biblioteca1;
    private BibliotecaM biblioteca2;

    private final String CPFCliente = "11122255566";
    private final String CPFClienteFormatado = "111.222.555-66";

    private final String CPFEmpregado = "11122233344";
    private final String CPFEmpregadoFormatado = "111.222.333-44";

    private final String ISBN = "9788535914849";
    private final String TOMBO = "EX001";

    @BeforeEach
    void setUp() {

        clientes = new ClienteC();
        empregados = new EmpregadoC();
        bibliotecas = new BibliotecaC();
        catalogo = new CatalogoC();
        emprestimos = new EmprestimoC();

        cadastrarCliente();
        cadastrarEmpregado();
        cadastrarBibliotecas();

        biblioteca1 = bibliotecas.buscarBibliotecaPorCodigo("BIB001");
        biblioteca2 = bibliotecas.buscarBibliotecaPorCodigo("BIB002");

        cadastrarObra(biblioteca1);
        cadastrarExemplar(biblioteca1);
    }

    private void cadastrarCliente() {

        String entrada = String.join("\n",
            CPFCliente,
            "Murilo",
            "67992788082",
            "09102005",
            "M"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            clientes.cadastrarCliente(sc);
        }
    }

    private void cadastrarEmpregado() {

        String entrada = String.join("\n",
            CPFEmpregado,
            "Luiz",
            "67999998888",
            "21041973",
            "Bibliotecario",
            "M"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            empregados.cadastrarEmpregado(sc);
        }
    }

    private void cadastrarBibliotecas() {

        String entrada1 = String.join("\n",
            "BIB001",
            "Biblioteca Central",
            "Rua A",
            "08:00 às 18:00"
        ) + "\n";

        String entrada2 = String.join("\n",
            "BIB002",
            "Biblioteca Universitaria",
            "Rua B",
            "09:00 às 17:00"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada1)) {
            bibliotecas.cadastrarBiblioteca(sc);
        }

        try (Scanner sc = new Scanner(entrada2)) {
            bibliotecas.cadastrarBiblioteca(sc);
        }
    }

    private void cadastrarObra(BibliotecaM biblioteca) {

        String entrada = String.join("\n",
            ISBN,
            "Dom Casmurro",
            "Machado de Assis",
            "Companhia das Letras",
            "Romance",
            "1899"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            catalogo.cadastrarObra(sc, biblioteca);
        }
    }

    private void cadastrarExemplar(BibliotecaM biblioteca) {

        String entrada = String.join("\n",
            ISBN,
            TOMBO,
            "Estante A"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            catalogo.cadastrarExemplar(sc, biblioteca);
        }
    }

    private void realizarEmprestimo() {

        String entrada = String.join("\n",
            CPFEmpregadoFormatado,
            "BIB001",
            TOMBO,
            CPFClienteFormatado
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.emprestarLivro(
                bibliotecas,
                catalogo,
                empregados,
                clientes,
                sc
            );
        }
    }

    @Test
    void deveRealizarEmprestimoComSucesso() {

        realizarEmprestimo();

        assertEquals(1, emprestimos.getVetEmprestimo().size());

        EmprestimoM emprestimo =
            emprestimos.getVetEmprestimo().get(0);

        ExemplarM exemplar =
            catalogo.buscarExemplarPorTombo(TOMBO, biblioteca1);

        assertTrue(emprestimo.isAtivo());
        assertFalse(exemplar.isDisponivel());

        assertSame(biblioteca1, exemplar.getBiblioteca());

        assertTrue(
            emprestimos.possuiEmprestimosAtivos(CPFClienteFormatado)
        );

        assertTrue(
            emprestimos.possuiEmprestimosAtivosEmpregado(CPFEmpregadoFormatado)
        );

        assertTrue(
            emprestimos.possuiEmprestimoAtivoExemplar(exemplar)
        );
    }

    @Test
    void deveDevolverExemplarComSucesso() {

        realizarEmprestimo();

        EmprestimoM emprestimo =
            emprestimos.getVetEmprestimo().get(0);

        ExemplarM exemplar =
            catalogo.buscarExemplarPorTombo(TOMBO, biblioteca1);

        String entrada = String.join("\n",
            "BIB001",
            CPFClienteFormatado,
            TOMBO
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.devolverLivro(bibliotecas, sc);
        }

        assertFalse(emprestimo.isAtivo());
        assertNotNull(emprestimo.getDataDevolucao());
        assertTrue(exemplar.isDisponivel());

        assertFalse(
            emprestimos.possuiEmprestimosAtivos(CPFClienteFormatado)
        );

        assertFalse(
            emprestimos.possuiEmprestimoAtivoExemplar(exemplar)
        );
    }

    @Test
    void naoDeveDevolverEmprestimoDuasVezes() {

        realizarEmprestimo();

        EmprestimoM emprestimo =
            emprestimos.getVetEmprestimo().get(0);

        String entrada = String.join("\n",
            "BIB001",
            CPFClienteFormatado,
            TOMBO
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.devolverLivro(bibliotecas, sc);
        }

        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.devolverLivro(bibliotecas, sc);
        }

        assertFalse(emprestimo.isAtivo());
        assertTrue(emprestimo.getExemplar().isDisponivel());
        assertEquals(1, emprestimos.getVetEmprestimo().size());
    }

    @Test
    void naoDeveRealizarEmprestimoParaClienteInativo() {

        clientes.buscarPorCPF(CPFClienteFormatado).desativar();

        String entrada = String.join("\n",
            CPFEmpregadoFormatado,
            "BIB001",
            TOMBO,
            CPFClienteFormatado
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.emprestarLivro(
                bibliotecas,
                catalogo,
                empregados,
                clientes,
                sc
            );
        }

        assertTrue(emprestimos.getVetEmprestimo().isEmpty());

        assertTrue(
            catalogo.buscarExemplarPorTombo(TOMBO, biblioteca1).isDisponivel()
        );
    }

    @Test
    void naoDeveRealizarEmprestimoPorEmpregadoInativo() {

        empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado).desativar();

        try (Scanner sc = new Scanner(CPFEmpregadoFormatado + "\n")) {
            emprestimos.emprestarLivro(
                bibliotecas,
                catalogo,
                empregados,
                clientes,
                sc
            );
        }

        assertTrue(emprestimos.getVetEmprestimo().isEmpty());

        assertTrue(
            catalogo.buscarExemplarPorTombo(TOMBO, biblioteca1).isDisponivel()
        );
    }

    @Test
    void naoDeveEmprestarExemplarIndisponivel() {

        catalogo.buscarExemplarPorTombo(TOMBO, biblioteca1)
            .emprestarExemplar();

        String entrada = String.join("\n",
            CPFEmpregadoFormatado,
            "BIB001"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.emprestarLivro(
                bibliotecas,
                catalogo,
                empregados,
                clientes,
                sc
            );
        }

        assertTrue(emprestimos.getVetEmprestimo().isEmpty());

        assertFalse(
            catalogo.buscarExemplarPorTombo(TOMBO, biblioteca1).isDisponivel()
        );
    }

    @Test
    void naoDeveDevolverEmprestimoUtilizandoBibliotecaErrada() {

        realizarEmprestimo();

        String entrada = String.join("\n",
            "BIB002",
            CPFClienteFormatado,
            TOMBO
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.devolverLivro(bibliotecas, sc);
        }

        EmprestimoM emprestimo =
            emprestimos.getVetEmprestimo().get(0);

        assertTrue(emprestimo.isAtivo());
        assertFalse(emprestimo.getExemplar().isDisponivel());
    }

    @Test
    void mesmoTomboEmBibliotecasDiferentesNaoDeveConfundirExemplares() {

        cadastrarObra(biblioteca2);
        cadastrarExemplar(biblioteca2);

        ExemplarM exemplar1 =
            catalogo.buscarExemplarPorTombo(TOMBO, biblioteca1);

        ExemplarM exemplar2 =
            catalogo.buscarExemplarPorTombo(TOMBO, biblioteca2);

        assertNotNull(exemplar1);
        assertNotNull(exemplar2);

        assertNotSame(exemplar1, exemplar2);

        assertSame(biblioteca1, exemplar1.getBiblioteca());
        assertSame(biblioteca2, exemplar2.getBiblioteca());
    }
}