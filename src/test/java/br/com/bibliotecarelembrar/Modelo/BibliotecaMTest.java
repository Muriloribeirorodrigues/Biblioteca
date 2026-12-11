package br.com.bibliotecarelembrar.Modelo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BibliotecaMTest {

    private BibliotecaM biblioteca;

    @BeforeEach
    void setUp() {
        biblioteca = new BibliotecaM(
            "BIB001",
            "Biblioteca Central",
            "Rua A",
            "08:00 às 18:00"
        );
    }

    @Test
    void deveCriarBibliotecaComSucesso() {

        assertEquals("BIB001", biblioteca.getCodigo());
        assertEquals("Biblioteca Central", biblioteca.getNome());
        assertEquals("Rua A", biblioteca.getEndereco());
        assertEquals("08:00 às 18:00", biblioteca.getHorarioFuncionamento());
    }

    @Test
    void deveAtualizarDadosDaBiblioteca() {

        biblioteca.setNome("Biblioteca Municipal");
        biblioteca.setEndereco("Rua B");
        biblioteca.setHorarioFuncionamento("07:00 às 17:00");

        assertEquals("Biblioteca Municipal", biblioteca.getNome());
        assertEquals("Rua B", biblioteca.getEndereco());
        assertEquals("07:00 às 17:00", biblioteca.getHorarioFuncionamento());
    }

    @Test
    void naoDevePermitirNomeVazio() {

        assertThrows(
            IllegalArgumentException.class,
            () -> biblioteca.setNome("")
        );
    }

    @Test
    void naoDevePermitirEnderecoNulo() {

        assertThrows(
            IllegalArgumentException.class,
            () -> biblioteca.setEndereco(null)
        );
    }

    @Test
    void toStringDeveApresentarDadosDaBiblioteca() {

        String resultado = biblioteca.toString();

        assertTrue(resultado.contains("BIB001"));
        assertTrue(resultado.contains("Biblioteca Central"));
        assertTrue(resultado.contains("Rua A"));
    }
}