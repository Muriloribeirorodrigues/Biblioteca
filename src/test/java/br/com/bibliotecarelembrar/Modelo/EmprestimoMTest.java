package br.com.bibliotecarelembrar.Modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EmprestimoMTest {

    private ClienteM cliente;
    private EmpregadoM empregado;
    private BibliotecaM biblioteca;
    private ObraM obra;
    private ExemplarM exemplar;

    @BeforeEach
    void setUp() {

        cliente = new ClienteM(
            "Murilo",
            "67992782850",
            "11122255566",
            LocalDate.of(2005, 10, 9),
            'M'
        );

        empregado = new EmpregadoM(
            "Luiz",
            "67992956360",
            "11122233344",
            LocalDate.of(1973, 4, 21),
            "Bibliotecario",
            'M'
        );

        biblioteca = new BibliotecaM(
            "BIB001",
            "Biblioteca Central",
            "Rua A",
            "08:00 às 18:00"
        );

        obra = new ObraM(
            "9788535914849",
            "Dom Casmurro",
            "Machado de Assis",
            "Companhia das Letras",
            "Romance",
            1899
        );

        exemplar = new ExemplarM(
            "EX001",
            "Estante A",
            obra,
            biblioteca
        );
    }

    @Test
    void deveCriarEmprestimoComSucesso() {

        LocalDateTime agora = LocalDateTime.now();

        EmprestimoM emprestimo = new EmprestimoM(
            cliente,
            empregado,
            exemplar,
            agora,
            agora.plusDays(14),
            null
        );

        assertTrue(emprestimo.isAtivo());
        assertSame(cliente, emprestimo.getCliente());
        assertSame(empregado, emprestimo.getEmpregado());
        assertSame(exemplar, emprestimo.getExemplar());
        assertNull(emprestimo.getDataDevolucao());
    }

    @Test
    void deveDevolverEmprestimoComSucesso() {

        LocalDateTime agora = LocalDateTime.now();

        EmprestimoM emprestimo = new EmprestimoM(
            cliente,
            empregado,
            exemplar,
            agora,
            agora.plusDays(14),
            null
        );

        emprestimo.devolver();

        assertFalse(emprestimo.isAtivo());
        assertNotNull(emprestimo.getDataDevolucao());
    }

    @Test
    void naoDeveDevolverEmprestimoDuasVezes() {

        LocalDateTime agora = LocalDateTime.now();

        EmprestimoM emprestimo = new EmprestimoM(
            cliente,
            empregado,
            exemplar,
            agora,
            agora.plusDays(14),
            null
        );

        emprestimo.devolver();

        assertThrows(
            IllegalStateException.class,
            () -> emprestimo.devolver()
        );
    }

    @Test
    void naoDeveCriarEmprestimoComClienteNulo() {

        LocalDateTime agora = LocalDateTime.now();

        assertThrows(
            IllegalArgumentException.class,
            () -> new EmprestimoM(
                null,
                empregado,
                exemplar,
                agora,
                agora.plusDays(14),
                null
            )
        );
    }

    @Test
    void naoDeveCriarEmprestimoComPrazoAnterior() {

        LocalDateTime agora = LocalDateTime.now();

        assertThrows(
            IllegalArgumentException.class,
            () -> new EmprestimoM(
                cliente,
                empregado,
                exemplar,
                agora,
                agora.minusDays(1),
                null
            )
        );
    }

    @Test
    void deveIdentificarEmprestimoAtrasado() {

        LocalDateTime agora = LocalDateTime.now();

        EmprestimoM emprestimo = new EmprestimoM(
            cliente,
            empregado,
            exemplar,
            agora.minusDays(15),
            agora.minusDays(1),
            null
        );

        assertTrue(emprestimo.estaAtrasado());
        assertTrue(emprestimo.diasDeAtraso() >= 1);
    }

    @Test
    void emprestimoDentroDoPrazoNaoDeveApresentarAtraso() {

        LocalDateTime agora = LocalDateTime.now();

        EmprestimoM emprestimo = new EmprestimoM(
            cliente,
            empregado,
            exemplar,
            agora,
            agora.plusDays(14),
            null
        );

        assertFalse(emprestimo.estaAtrasado());
        assertEquals(0, emprestimo.diasDeAtraso());
    }

    @Test
    void toStringDeveApresentarDadosDoEmprestimo() {

        LocalDateTime agora = LocalDateTime.now();

        EmprestimoM emprestimo = new EmprestimoM(
            cliente,
            empregado,
            exemplar,
            agora,
            agora.plusDays(14),
            null
        );

        String resultado = emprestimo.toString();

        assertTrue(resultado.contains("Murilo"));
        assertTrue(resultado.contains("Dom Casmurro"));
        assertTrue(resultado.contains("EX001"));
        assertTrue(resultado.contains("Biblioteca Central"));
        assertTrue(resultado.contains("Luiz"));
    }
}