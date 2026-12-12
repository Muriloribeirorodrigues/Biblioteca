
package br.com.bibliotecarelembrar.Controle;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecarelembrar.Modelo.ObraM;

class ObraCTest {

    private ObraC obras;
    private final String ISBN = "9788535914849";

    @BeforeEach
    void setUp() {
        obras = new ObraC();
    }

    private void cadastrarObra(String isbn) {
        String entrada = String.join("\n",
            isbn,
            "Dom Casmurro",
            "Machado de Assis",
            "Companhia das Letras",
            "Romance",
            "1899"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            obras.cadastrarObra(sc);
        }
    }

    @Test
    void deveCadastrarObraComSucesso() {
        cadastrarObra(ISBN);

        ObraM obra = obras.buscarPorISBN(ISBN);

        assertNotNull(obra);
        assertEquals("Dom Casmurro", obra.getNomeDoLivro());
        assertEquals("Machado de Assis", obra.getAutor());
        assertEquals(1899, obra.getAnoPublicacao());
        assertEquals(1, obras.getVetObras().size());
    }

    @Test
    void naoDeveCadastrarDuasObrasComMesmoISBN() {
        cadastrarObra(ISBN);
        cadastrarObra(ISBN);

        assertEquals(1, obras.getVetObras().size());
    }

    @Test
    void deveReconhecerISBN10EISBN13ComoAMesmaObra() {
        cadastrarObra("8535914846");

        assertNotNull(obras.buscarPorISBN(ISBN));
        assertEquals(ISBN, obras.buscarPorISBN("8535914846").getIsbn());
        assertEquals(1, obras.getVetObras().size());
    }

    @Test
    void naoDeveEncontrarISBNInvalido() {
        cadastrarObra(ISBN);

        assertNull(obras.buscarPorISBN("1111111111111"));
    }

    @Test
    void deveRemoverObraEExemplaresAssociados() {
        cadastrarObra(ISBN);

        ExemplarC exemplares = new ExemplarC();
        br.com.bibliotecarelembrar.Modelo.BibliotecaM biblioteca =
            new br.com.bibliotecarelembrar.Modelo.BibliotecaM(
                "BIB001", "Biblioteca Central", "Rua A", "08:00 às 18:00"
            );

        try (Scanner sc = new Scanner(ISBN + "\nEX001\nEstante A\n")) {
            exemplares.cadastrarExemplar(sc, biblioteca, obras);
        }

        try (Scanner sc = new Scanner(ISBN + "\n")) {
            obras.removerObra(sc, new EmprestimoC(), exemplares);
        }

        assertNull(obras.buscarPorISBN(ISBN));
        assertNull(exemplares.buscarExemplarPorTombo("EX001", biblioteca));
    }

    @Test
    void devePermitirObrasComMesmoNomeEISBNsDiferentes() {

        cadastrarObra("9788535914849");
        cadastrarObra("9788535914856");

        assertEquals(2, obras.getVetObras().size());
        
        assertNotNull(obras.buscarPorISBN("9788535914849"));
        assertNotNull(obras.buscarPorISBN("9788535914856"));
    }
}
