package br.com.bibliotecarelembrar.Controle;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.ClienteM;
import br.com.bibliotecarelembrar.Modelo.EmpregadoM;
import br.com.bibliotecarelembrar.Modelo.EmprestimoM;
import br.com.bibliotecarelembrar.Modelo.ExemplarM;
import br.com.bibliotecarelembrar.Modelo.ObraM;

class EmpregadoCTest {

    private EmpregadoC empregados;
    private EmprestimoC emprestimos;

    private final String CPFEmpregado = "11122233344";
    private final String CPFEmpregadoFormatado = "111.222.333-44";

    @BeforeEach
    void setUp() {

        empregados = new EmpregadoC();
        emprestimos = new EmprestimoC();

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

    @Test
    void deveCadastrarEmpregadoComSucesso() {

        EmpregadoM cadastrado =
            empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado);

        assertNotNull(cadastrado);
        assertEquals("Luiz", cadastrado.getNome());
        assertEquals("Bibliotecario", cadastrado.getCargo());
    }

    @Test
    void naoDeveCadastrarEmpregadoComCPFDuplicado() {

        String entrada = CPFEmpregadoFormatado + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            empregados.cadastrarEmpregado(sc);
        }

        assertNotNull(
            empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado)
        );
    }

    @Test
    void deveAtualizarCadastroDoEmpregado() {

        String entrada = String.join("\n",
            CPFEmpregadoFormatado,
            "6",
            "Luiz Novo",
            "67992788082",
            "09102005",
            "M",
            "Atendente",
            "7"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            empregados.atualizarDadosEmpregado(sc);
        }

        EmpregadoM atualizado =
            empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado);

        assertNotNull(atualizado);
        assertEquals("Luiz Novo", atualizado.getNome());
        assertEquals("(67)99999-8888", atualizado.getTelefone());
        assertEquals(LocalDate.of(2005, 10, 9), atualizado.getNascimento());
        assertEquals("Atendente", atualizado.getCargo());
    }

    @Test
    void deveRemoverEReativarEmpregado() {

        EmpregadoM original =
            empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado);

        assertNotNull(original);

        try (Scanner sc = new Scanner(CPFEmpregadoFormatado + "\n")) {
            empregados.removeEmpregado(sc, emprestimos);
        }

        assertNull(
            empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado)
        );

        try (Scanner sc = new Scanner(CPFEmpregadoFormatado + "\n")) {
            empregados.reativarCadastro(sc);
        }

        EmpregadoM reativado =
            empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado);

        assertNotNull(reativado);
        assertTrue(reativado.isAtivo());
        assertSame(original, reativado);
    }

    @Test
    void naoDeveRemoverEmpregadoComEmprestimoAtivo() {

        EmpregadoM empregado =
            empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado);

        ClienteM cliente = new ClienteM(
            "Murilo",
            "67992782850",
            "03772709117",
            LocalDate.of(2005, 10, 9),
            'M'
        );

        BibliotecaM biblioteca = new BibliotecaM(
            "BIB001",
            "Biblioteca Central",
            "Rua A",
            "08:00 às 18:00"
        );

        ObraM obra = new ObraM(
            "9788535914849",
            "Dom Casmurro",
            "Machado de Assis",
            "Companhia das Letras",
            "Romance",
            1899
        );

        ExemplarM exemplar = new ExemplarM(
            "EX001",
            "Estante A",
            obra,
            biblioteca
        );

        exemplar.emprestarExemplar();

        LocalDateTime agora = LocalDateTime.now();

        EmprestimoM emprestimo = new EmprestimoM(
            cliente,
            empregado,
            exemplar,
            agora,
            agora.plusDays(14),
            null
        );

        emprestimos.registrarEmprestimo(emprestimo);

        try (Scanner sc = new Scanner(CPFEmpregadoFormatado + "\n")) {
            empregados.removeEmpregado(sc, emprestimos);
        }

        assertTrue(empregado.isAtivo());
        assertNotNull(
            empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado)
        );
    }
}