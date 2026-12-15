
package br.com.bibliotecarelembrar.Modelo;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ObraMTest {

    private ObraM obra;

    @BeforeEach
    void setUp() {
        obra = new ObraM(
            "9788535914849",
            "Dom Casmurro",
            "Machado de Assis",
            "Companhia das Letras",
            "Romance",
            1899
        );
    }

    @Test
    void deveCriarObraComSucesso() {

        assertEquals("9788535914849", obra.getIsbn());
        assertEquals("Dom Casmurro", obra.getNomeDoLivro());
        assertEquals("Machado de Assis", obra.getAutor());
        assertEquals("Companhia das Letras", obra.getEditora());
        assertEquals("Romance", obra.getGenero());
        assertEquals(1899, obra.getAnoPublicacao());
    }

    @Test
    void deveAtualizarDadosDaObra() {

        obra.setNomeDoLivro("Memorias Postumas");
        obra.setAutor("Machado");
        obra.setEditora("Editora Nova");
        obra.setGenero("Literatura");
        obra.setAnoPublicacao(1881);

        assertEquals("Memorias Postumas", obra.getNomeDoLivro());
        assertEquals("Machado", obra.getAutor());
        assertEquals("Editora Nova", obra.getEditora());
        assertEquals("Literatura", obra.getGenero());
        assertEquals(1881, obra.getAnoPublicacao());
    }

    @Test
    void naoDevePermitirNomeVazio() {

        assertThrows(
            IllegalArgumentException.class,
            () -> obra.setNomeDoLivro("")
        );
    }

    @Test
    void naoDevePermitirAnoNegativo() {

        assertThrows(
            IllegalArgumentException.class,
            () -> obra.setAnoPublicacao(-1)
        );
    }

    @Test
    void naoDevePermitirAnoZero() {

        assertThrows(
            IllegalArgumentException.class,
            () -> obra.setAnoPublicacao(0)
        );
    }

    @Test
    void naoDevePermitirAnoDePublicacaoFuturo() {
        assertThrows(
            IllegalArgumentException.class,
            () -> obra.setAnoPublicacao(java.time.LocalDate.now().getYear() + 1)
        );
    }

    @Test
    void toStringDeveApresentarDadosDaObra() {

        String resultado = obra.toString();

        assertTrue(resultado.contains("Dom Casmurro"));
        assertTrue(resultado.contains("Machado de Assis"));
        assertTrue(resultado.contains("1899"));
    }

    @Test
    void deveAceitarISBNCom13Digitos() {
        assertDoesNotThrow(
            () -> ValidadorM.formatarISBN("1234567890123")
        );
    }

    @Test
    void naoDeveAceitarISBNComMenosDe13Digitos() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidadorM.formatarISBN("123456789012")
        );
    }

    @Test
    void naoDeveAceitarISBNComMaisDe13Digitos() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidadorM.formatarISBN("12345678901234")
        );
    }

    @Test
    void naoDeveAceitarISBNComLetras() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ValidadorM.formatarISBN("1234567890ABC")
        );
    }
}
