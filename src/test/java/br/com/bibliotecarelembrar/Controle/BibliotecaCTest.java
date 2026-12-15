package br.com.bibliotecarelembrar.Controle;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecarelembrar.Modelo.BibliotecaM;

class BibliotecaCTest {

    private BibliotecaC bibliotecas;

    @BeforeEach
    void setUp() {
        bibliotecas = new BibliotecaC();
    }

    private void cadastrarBiblioteca(String codigo, String nome) {

        String entrada = String.join("\n",
            codigo,
            nome,
            "Rua A",
            "08:00 às 18:00"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            bibliotecas.cadastrarBiblioteca(sc);
        }
    }

    @Test
    void deveCadastrarBibliotecaComSucesso() {

        cadastrarBiblioteca("BIB001", "Biblioteca Central");

        BibliotecaM cadastrada =
            bibliotecas.buscarBibliotecaPorCodigo("BIB001");

        assertNotNull(cadastrada);
        assertEquals("Biblioteca Central", cadastrada.getNome());
        assertEquals("Rua A", cadastrada.getEndereco());
    }

    @Test
    void deveCadastrarMaisDeUmaBiblioteca() {

        cadastrarBiblioteca("BIB001", "Biblioteca Central");
        cadastrarBiblioteca("BIB002", "Biblioteca Universitaria");

        assertEquals(2, bibliotecas.getvetBiblioteca().size());

        assertNotNull(bibliotecas.buscarBibliotecaPorCodigo("BIB001"));
        assertNotNull(bibliotecas.buscarBibliotecaPorCodigo("BIB002"));
    }

    @Test
    void naoDeveCadastrarBibliotecasComMesmoCodigo() {

        cadastrarBiblioteca("BIB001", "Biblioteca Central");
        cadastrarBiblioteca("BIB001", "Outra Biblioteca");

        assertEquals(1, bibliotecas.getvetBiblioteca().size());

        assertEquals(
            "Biblioteca Central",
            bibliotecas.buscarBibliotecaPorCodigo("BIB001").getNome()
        );
    }

    @Test
    void deveIgnorarDiferencaEntreMaiusculasEMinusculasNoCodigo() {

        cadastrarBiblioteca("BIB001", "Biblioteca Central");

        assertNotNull(
            bibliotecas.buscarBibliotecaPorCodigo("bib001")
        );

        assertNotNull(
            bibliotecas.buscarBibliotecaPorCodigo("BIB001")
        );
    }

    @Test
    void deveRetornarNullParaBibliotecaInexistente() {

        assertNull(
            bibliotecas.buscarBibliotecaPorCodigo("BIB999")
        );
    }

    @Test
    void deveAtualizarEnderecoDaBiblioteca() {

        cadastrarBiblioteca("BIB001", "Biblioteca Central");

        String entrada = String.join("\n",
            "BIB001",
            "2",
            "Rua B",
            "4"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            bibliotecas.atualizarDadosBiblioteca(sc);
        }

        assertEquals(
            "Rua B",
            bibliotecas.buscarBibliotecaPorCodigo("BIB001").getEndereco()
        );
    }

    @Test
    void deveAtualizarHorarioDaBiblioteca() {

        cadastrarBiblioteca("BIB001", "Biblioteca Central");

        String entrada = String.join("\n",
            "BIB001",
            "3",
            "07:00 às 17:00",
            "4"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            bibliotecas.atualizarDadosBiblioteca(sc);
        }

        assertEquals(
            "07:00 às 17:00",
            bibliotecas.buscarBibliotecaPorCodigo("BIB001").getHorarioFuncionamento()
        );
    }

    @Test
    void atualizarUmaBibliotecaNaoDeveAlterarOutra() {

        cadastrarBiblioteca("BIB001", "Biblioteca Central");
        cadastrarBiblioteca("BIB002", "Biblioteca Universitaria");

        String entrada = "BIB001\n1\nNovo nome\n4\n";

        try (Scanner sc = new Scanner(entrada)) {
            bibliotecas.atualizarDadosBiblioteca(sc);
        }

        assertEquals(
            "Novo nome",
            bibliotecas.buscarBibliotecaPorCodigo("BIB001").getNome()
        );

        assertEquals(
            "Biblioteca Universitaria",
            bibliotecas.buscarBibliotecaPorCodigo("BIB002").getNome()
        );
    }
}