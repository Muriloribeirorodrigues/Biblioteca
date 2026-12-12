
package br.com.bibliotecarelembrar.Controle;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.ClienteM;
import br.com.bibliotecarelembrar.Modelo.EmpregadoM;
import br.com.bibliotecarelembrar.Modelo.EmprestimoM;
import br.com.bibliotecarelembrar.Modelo.ExemplarM;

class EmprestimoFluxoTest {

    private ClienteC clientes;
    private EmpregadoC empregados;
    private BibliotecaC bibliotecas;
    private ObraC obras;
    private ExemplarC exemplares;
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
        obras = new ObraC();
        exemplares = new ExemplarC();
        emprestimos = new EmprestimoC();

        cadastrarCliente();
        cadastrarEmpregado();
        cadastrarBibliotecas();

        biblioteca1 = bibliotecas.buscarBibliotecaPorCodigo("BIB001");
        biblioteca2 = bibliotecas.buscarBibliotecaPorCodigo("BIB002");

        cadastrarObra();
        cadastrarExemplar(biblioteca1);
    }

    private void cadastrarCliente() {
        String entrada = String.join("\n",
            CPFCliente, "Murilo", "67992788082", "09102005", "M"
        ) + "\n";
        try (Scanner sc = new Scanner(entrada)) {
            clientes.cadastrarCliente(sc);
        }
    }

    private void cadastrarEmpregado() {
        String entrada = String.join("\n",
            CPFEmpregado, "Luiz", "67999998888", "21041973", "Bibliotecario", "M"
        ) + "\n";
        try (Scanner sc = new Scanner(entrada)) {
            empregados.cadastrarEmpregado(sc);
        }
    }

    private void cadastrarBibliotecas() {
        String entrada1 = String.join("\n",
            "BIB001", "Biblioteca Central", "Rua A", "08:00 às 18:00"
        ) + "\n";
        String entrada2 = String.join("\n",
            "BIB002", "Biblioteca Universitaria", "Rua B", "09:00 às 17:00"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada1)) {
            bibliotecas.cadastrarBiblioteca(sc);
        }
        try (Scanner sc = new Scanner(entrada2)) {
            bibliotecas.cadastrarBiblioteca(sc);
        }
    }

    private void cadastrarObra() {
        String entrada = String.join("\n",
            ISBN, "Dom Casmurro", "Machado de Assis",
            "Companhia das Letras", "Romance", "1899"
        ) + "\n";
        try (Scanner sc = new Scanner(entrada)) {
            obras.cadastrarObra(sc);
        }
    }

    private void cadastrarExemplar(BibliotecaM biblioteca) {
        String entrada = String.join("\n", ISBN, TOMBO, "Estante A") + "\n";
        try (Scanner sc = new Scanner(entrada)) {
            exemplares.cadastrarExemplar(sc, biblioteca, obras);
        }
    }

    private void realizarEmprestimo() {
        String entrada = String.join("\n",
            CPFEmpregadoFormatado, "BIB001", TOMBO, CPFClienteFormatado
        ) + "\n";
        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.emprestarLivro(
                bibliotecas, exemplares, empregados, clientes, sc
            );
        }
    }

    @Test
    void deveRealizarEmprestimoComSucesso() {
        realizarEmprestimo();

        assertEquals(1, emprestimos.getVetEmprestimo().size());
        EmprestimoM emprestimo = emprestimos.getVetEmprestimo().get(0);
        ExemplarM exemplar = exemplares.buscarExemplarPorTombo(TOMBO, biblioteca1);

        assertTrue(emprestimo.isAtivo());
        assertFalse(exemplar.isDisponivel());
        assertSame(biblioteca1, exemplar.getBiblioteca());
        assertTrue(emprestimos.possuiEmprestimosAtivos(CPFClienteFormatado));
        assertTrue(emprestimos.possuiEmprestimosAtivosEmpregado(CPFEmpregadoFormatado));
        assertTrue(emprestimos.possuiEmprestimoAtivoExemplar(exemplar));
    }

    @Test
    void deveDevolverExemplarComSucesso() {
        realizarEmprestimo();
        EmprestimoM emprestimo = emprestimos.getVetEmprestimo().get(0);
        ExemplarM exemplar = exemplares.buscarExemplarPorTombo(TOMBO, biblioteca1);

        String entrada = String.join("\n", "BIB001", CPFClienteFormatado, TOMBO) + "\n";
        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.devolverLivro(bibliotecas, exemplares, clientes, sc);
        }

        assertFalse(emprestimo.isAtivo());
        assertNotNull(emprestimo.getDataDevolucao());
        assertTrue(exemplar.isDisponivel());
        assertFalse(emprestimos.possuiEmprestimosAtivos(CPFClienteFormatado));
        assertFalse(emprestimos.possuiEmprestimoAtivoExemplar(exemplar));
    }

    @Test
    void naoDeveDevolverEmprestimoDuasVezes() {
        realizarEmprestimo();
        EmprestimoM emprestimo = emprestimos.getVetEmprestimo().get(0);
        String entrada = String.join("\n", "BIB001", CPFClienteFormatado, TOMBO) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.devolverLivro(bibliotecas, exemplares, clientes, sc);
        }
        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.devolverLivro(bibliotecas, exemplares, clientes, sc);
        }

        assertFalse(emprestimo.isAtivo());
        assertTrue(emprestimo.getExemplar().isDisponivel());
        assertEquals(1, emprestimos.getVetEmprestimo().size());
    }

    @Test
    void naoDeveRealizarEmprestimoParaClienteInativo() {
        ClienteM cliente = clientes.buscarPorCPF(CPFClienteFormatado);
        cliente.desativar();

        String entrada = String.join("\n",
            CPFEmpregadoFormatado, "BIB001", TOMBO, CPFClienteFormatado
        ) + "\n";
        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.emprestarLivro(bibliotecas, exemplares, empregados, clientes, sc);
        }

        assertTrue(emprestimos.getVetEmprestimo().isEmpty());
        assertTrue(exemplares.buscarExemplarPorTombo(TOMBO, biblioteca1).isDisponivel());
    }

    @Test
    void naoDeveRealizarEmprestimoPorEmpregadoInativo() {
        empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado).desativar();

        try (Scanner sc = new Scanner(CPFEmpregadoFormatado + "\n")) {
            emprestimos.emprestarLivro(bibliotecas, exemplares, empregados, clientes, sc);
        }

        assertTrue(emprestimos.getVetEmprestimo().isEmpty());
        assertTrue(exemplares.buscarExemplarPorTombo(TOMBO, biblioteca1).isDisponivel());
    }

    @Test
    void naoDeveEmprestarExemplarIndisponivel() {
        exemplares.buscarExemplarPorTombo(TOMBO, biblioteca1).emprestarExemplar();

        String entrada = String.join("\n", CPFEmpregadoFormatado, "BIB001") + "\n";
        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.emprestarLivro(bibliotecas, exemplares, empregados, clientes, sc);
        }

        assertTrue(emprestimos.getVetEmprestimo().isEmpty());
        assertFalse(exemplares.buscarExemplarPorTombo(TOMBO, biblioteca1).isDisponivel());
    }

    @Test
    void naoDeveDevolverEmprestimoUtilizandoBibliotecaErrada() {
        realizarEmprestimo();
        String entrada = String.join("\n", "BIB002", CPFClienteFormatado, TOMBO) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            emprestimos.devolverLivro(bibliotecas, exemplares, clientes, sc);
        }

        EmprestimoM emprestimo = emprestimos.getVetEmprestimo().get(0);
        assertTrue(emprestimo.isAtivo());
        assertFalse(emprestimo.getExemplar().isDisponivel());
    }

    @Test
    void mesmoTomboEmBibliotecasDiferentesNaoDeveConfundirExemplares() {
        cadastrarExemplar(biblioteca2);

        ExemplarM exemplar1 = exemplares.buscarExemplarPorTombo(TOMBO, biblioteca1);
        ExemplarM exemplar2 = exemplares.buscarExemplarPorTombo(TOMBO, biblioteca2);

        assertNotNull(exemplar1);
        assertNotNull(exemplar2);
        assertNotSame(exemplar1, exemplar2);
        assertSame(exemplar1.getObra(), exemplar2.getObra());
        assertSame(biblioteca1, exemplar1.getBiblioteca());
        assertSame(biblioteca2, exemplar2.getBiblioteca());
    }

    @Test
    void regrasDeEmprestimoPodemSerChamadasSemScanner() {
        EmpregadoM empregado = empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado);
        ClienteM cliente = clientes.buscarPorCPF(CPFClienteFormatado);
        ExemplarM exemplar = exemplares.buscarExemplarPorTombo(TOMBO, biblioteca1);

        EmprestimoM criado = emprestimos.emprestar(empregado, cliente, exemplar);
        assertNotNull(criado);
        assertTrue(criado.isAtivo());
        assertFalse(exemplar.isDisponivel());

        EmprestimoM devolvido = emprestimos.devolver(cliente, exemplar);
        assertSame(criado, devolvido);
        assertFalse(devolvido.isAtivo());
        assertTrue(exemplar.isDisponivel());
    }
}
