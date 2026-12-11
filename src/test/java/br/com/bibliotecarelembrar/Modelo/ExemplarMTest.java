package br.com.bibliotecarelembrar.Modelo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExemplarMTest {

    private BibliotecaM biblioteca;
    private ObraM obra;
    private ExemplarM exemplar;

    @BeforeEach
    void setUp() {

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
    void exemplarDeveComecarDisponivelEAtivo() {

        assertTrue(exemplar.isDisponivel());
        assertTrue(exemplar.isAtivo());
    }

    @Test
    void deveEmprestarExemplarComSucesso() {

        exemplar.emprestarExemplar();

        assertFalse(exemplar.isDisponivel());
        assertTrue(exemplar.isAtivo());
    }

    @Test
    void naoDeveEmprestarExemplarIndisponivel() {

        exemplar.emprestarExemplar();

        assertThrows(
            IllegalStateException.class,
            () -> exemplar.emprestarExemplar()
        );
    }

    @Test
    void deveDevolverExemplarComSucesso() {

        exemplar.emprestarExemplar();
        exemplar.devolverExemplar();

        assertTrue(exemplar.isDisponivel());
        assertTrue(exemplar.isAtivo());
    }

    @Test
    void naoDeveDevolverExemplarDisponivel() {

        assertThrows(
            IllegalStateException.class,
            () -> exemplar.devolverExemplar()
        );
    }

    @Test
    void deveRetirarExemplarDeCirculacao() {

        exemplar.retirarDeCirculacao();

        assertFalse(exemplar.isAtivo());
        assertFalse(exemplar.isDisponivel());
    }

    @Test
    void naoDeveRetirarExemplarEmprestadoDeCirculacao() {

        exemplar.emprestarExemplar();

        assertThrows(
            IllegalStateException.class,
            () -> exemplar.retirarDeCirculacao()
        );
    }

    @Test
    void naoDeveEmprestarExemplarForaDeCirculacao() {

        exemplar.retirarDeCirculacao();

        assertThrows(
            IllegalStateException.class,
            () -> exemplar.emprestarExemplar()
        );
    }

    @Test
    void deveAtualizarLocalizacao() {

        exemplar.setLocalizacao("Estante B");

        assertEquals("Estante B", exemplar.getLocalizacao());
    }

    @Test
    void exemplarDeveManterReferenciaDaObraEBiblioteca() {

        assertSame(obra, exemplar.getObra());
        assertSame(biblioteca, exemplar.getBiblioteca());
    }

    @Test
    void toStringDeveApresentarDadosDoExemplar() {

        String resultado = exemplar.toString();

        assertTrue(resultado.contains("EX001"));
        assertTrue(resultado.contains("Dom Casmurro"));
        assertTrue(resultado.contains("Biblioteca Central"));
        assertTrue(resultado.contains("Estante A"));
    }
}