
package br.com.bibliotecarelembrar.Controle;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.ExemplarM;
import br.com.bibliotecarelembrar.Modelo.ObraM;

class ExemplarCTest {

    private ExemplarC exemplares;
    private ObraC obras;
    private BibliotecaM biblioteca1;
    private BibliotecaM biblioteca2;
    private final String ISBN = "9788535914849";

    @BeforeEach
    void setUp() {
        exemplares = new ExemplarC();
        obras = new ObraC();
        biblioteca1 = new BibliotecaM(
            "BIB001", "Biblioteca Central", "Rua A", "08:00 às 18:00"
        );
        biblioteca2 = new BibliotecaM(
            "BIB002", "Biblioteca Universitaria", "Rua B", "09:00 às 17:00"
        );
        cadastrarObra();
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

    private void cadastrarExemplar(BibliotecaM biblioteca, String tombo, String localizacao) {
        String entrada = String.join("\n", ISBN, tombo, localizacao) + "\n";
        try (Scanner sc = new Scanner(entrada)) {
            exemplares.cadastrarExemplar(sc, biblioteca, obras);
        }
    }

    @Test
    void deveCadastrarExemplarAssociadoAObraEBiblioteca() {
        cadastrarExemplar(biblioteca1, "EX001", "Estante A");

        ExemplarM exemplar = exemplares.buscarExemplarPorTombo("EX001", biblioteca1);
        assertNotNull(exemplar);
        assertEquals("EX001", exemplar.getTombo());
        assertEquals("Estante A", exemplar.getLocalizacao());
        assertSame(obras.buscarPorISBN(ISBN), exemplar.getObra());
        assertSame(biblioteca1, exemplar.getBiblioteca());
    }

    @Test
    void mesmoISBNEmDuasBibliotecasDeveCompartilharAMesmaObra() {
        cadastrarExemplar(biblioteca1, "EX001", "Estante A");
        cadastrarExemplar(biblioteca2, "EX001", "Estante B");

        ExemplarM exemplar1 = exemplares.buscarExemplarPorTombo("EX001", biblioteca1);
        ExemplarM exemplar2 = exemplares.buscarExemplarPorTombo("EX001", biblioteca2);

        assertNotNull(exemplar1);
        assertNotNull(exemplar2);
        assertNotSame(exemplar1, exemplar2);
        assertSame(exemplar1.getObra(), exemplar2.getObra());
        assertSame(biblioteca1, exemplar1.getBiblioteca());
        assertSame(biblioteca2, exemplar2.getBiblioteca());
        assertEquals(1, obras.getVetObras().size());
    }

    @Test
    void naoDeveCadastrarTomboDuplicadoNaMesmaBiblioteca() {
        cadastrarExemplar(biblioteca1, "EX001", "Estante A");
        cadastrarExemplar(biblioteca1, "EX001", "Estante B");

        assertEquals(1, exemplares.getVetExemplares(biblioteca1).size());
        assertEquals(
            "Estante A",
            exemplares.buscarExemplarPorTombo("EX001", biblioteca1).getLocalizacao()
        );
    }

    @Test
    void devePermitirMesmoTomboEmBibliotecasDiferentes() {
        cadastrarExemplar(biblioteca1, "EX001", "Estante A");
        cadastrarExemplar(biblioteca2, "EX001", "Estante B");

        assertEquals(1, exemplares.getVetExemplares(biblioteca1).size());
        assertEquals(1, exemplares.getVetExemplares(biblioteca2).size());
        assertEquals("Estante A", exemplares.buscarExemplarPorTombo("EX001", biblioteca1).getLocalizacao());
        assertEquals("Estante B", exemplares.buscarExemplarPorTombo("EX001", biblioteca2).getLocalizacao());
    }

    @Test
    void naoDeveCadastrarExemplarDeObraInexistente() {
        String entrada = "1111111111111\nEX001\nEstante A\n";
        try (Scanner sc = new Scanner(entrada)) {
            exemplares.cadastrarExemplar(sc, biblioteca1, new ObraC());
        }
        assertTrue(exemplares.getVetExemplares(biblioteca1).isEmpty());
    }

    @Test
    void deveListarSomenteExemplaresDisponiveis() {
        cadastrarExemplar(biblioteca1, "EX001", "Estante A");
        cadastrarExemplar(biblioteca1, "EX002", "Estante B");
        exemplares.buscarExemplarPorTombo("EX001", biblioteca1).emprestarExemplar();

        assertEquals(1, exemplares.listarExemplaresDisponiveis(biblioteca1).size());
        assertEquals("EX002", exemplares.listarExemplaresDisponiveis(biblioteca1).get(0).getTombo());
    }

    @Test
    void deveAtualizarLocalizacaoDoExemplar() {
        cadastrarExemplar(biblioteca1, "EX001", "Estante A");
        try (Scanner sc = new Scanner("EX001\nEstante C\n")) {
            exemplares.atualizarLocalizacaoExemplar(sc, biblioteca1);
        }
        assertEquals("Estante C", exemplares.buscarExemplarPorTombo("EX001", biblioteca1).getLocalizacao());
    }

    @Test
    void deveRetirarExemplarDisponivelDeCirculacao() {
        cadastrarExemplar(biblioteca1, "EX001", "Estante A");
        try (Scanner sc = new Scanner("EX001\n")) {
            exemplares.retirarExemplar(sc, biblioteca1, new EmprestimoC());
        }

        ExemplarM exemplar = exemplares.buscarExemplarPorTombo("EX001", biblioteca1);
        assertNotNull(exemplar);
        assertFalse(exemplar.isAtivo());
        assertFalse(exemplar.isDisponivel());
    }
}
