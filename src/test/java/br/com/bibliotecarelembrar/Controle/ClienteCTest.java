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

class ClienteCTest {

    private ClienteC cliente;
    private EmprestimoC emprestimos;

    private final String CPFCliente = "11122255566";
    private final String CPFClienteFormatado = "111.222.555-66";

    @BeforeEach
    void setUp() {

        cliente = new ClienteC();
        emprestimos = new EmprestimoC();

        String entrada = String.join("\n",
            CPFCliente,
            "Murilo",
            "67992788082",
            "09102005",
            "M"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            cliente.cadastrarCliente(sc);
        }
    }

    @Test
    void deveCadastrarClienteComSucesso() {

        ClienteM cadastrado =
            cliente.buscarPorCPF(CPFClienteFormatado);

        assertNotNull(cadastrado);
        assertEquals("Murilo", cadastrado.getNome());
    }

    @Test
    void naoDeveCadastrarClienteComCPFDuplicado() {

        String entrada = CPFClienteFormatado + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            cliente.cadastrarCliente(sc);
        }

        assertNotNull(cliente.buscarPorCPF(CPFClienteFormatado));
    }

    @Test
    void deveAtualizarCadastroDoCliente() {

        String entrada = String.join("\n",
            CPFClienteFormatado,
            "5",
            "Murilo Novo",
            "67999998888",
            "21041973",
            "M",
            "6"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            cliente.atualizarDadosCliente(sc);
        }

        ClienteM atualizado =
            cliente.buscarPorCPF(CPFClienteFormatado);

        assertNotNull(atualizado);
        assertEquals("Murilo Novo", atualizado.getNome());
        assertEquals("(67)99295-6360", atualizado.getTelefone());
        assertEquals(LocalDate.of(1973, 4, 21), atualizado.getNascimento());
        assertEquals('M', atualizado.getSexo());
    }

    @Test
    void deveRemoverEReativarCadastroComSucesso() {

        assertNotNull(cliente.buscarPorCPF(CPFClienteFormatado));

        try (Scanner sc = new Scanner(CPFClienteFormatado + "\n")) {
            cliente.removerClientePorCPF(sc, emprestimos);
        }

        assertNull(cliente.buscarPorCPF(CPFClienteFormatado));

        try (Scanner sc = new Scanner(CPFClienteFormatado + "\n")) {
            cliente.reativarCadastro(sc);
        }

        ClienteM reativado =
            cliente.buscarPorCPF(CPFClienteFormatado);

        assertNotNull(reativado);
        assertTrue(reativado.isAtivo());
    }

    @Test
    void deveReativarCadastroInativoAoTentarCadastrarMesmoCPF() {

        ClienteM original = cliente.buscarPorCPF(CPFClienteFormatado);

        original.desativar();

        try (Scanner sc = new Scanner(CPFClienteFormatado + "\nS\n")) {
            cliente.cadastrarCliente(sc);
        }

        assertTrue(original.isAtivo());
        assertSame(original, cliente.buscarPorCPF(CPFClienteFormatado));
    }

    @Test
    void naoDeveRemoverClienteComEmprestimoAtivo() {

        ClienteM clienteCadastrado =
            cliente.buscarPorCPF(CPFClienteFormatado);

        EmpregadoM empregado = new EmpregadoM(
            "Luiz",
            "67999998888",
            "11122233344",
            LocalDate.of(1973, 4, 21),
            "Bibliotecario",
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
            clienteCadastrado,
            empregado,
            exemplar,
            agora,
            agora.plusDays(14),
            null
        );

        emprestimos.registrarEmprestimo(emprestimo);

        try (Scanner sc = new Scanner(CPFClienteFormatado + "\n")) {
            cliente.removerClientePorCPF(sc, emprestimos);
        }

        assertTrue(clienteCadastrado.isAtivo());
        assertNotNull(cliente.buscarPorCPF(CPFClienteFormatado));
    }

    @Test
    void deveManterCadastroOriginalAoReativar() {

        ClienteM original =
            cliente.buscarPorCPF(CPFClienteFormatado);

        original.desativar();

        try (Scanner sc = new Scanner(CPFClienteFormatado + "\n")) {
            cliente.reativarCadastro(sc);
        }

        assertSame(original, cliente.buscarPorCPF(CPFClienteFormatado));
    }
}