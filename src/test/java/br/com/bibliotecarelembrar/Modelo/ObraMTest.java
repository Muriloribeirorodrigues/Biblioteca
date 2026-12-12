
package br.com.bibliotecarelembrar.Modelo;

import static org.junit.jupiter.api.Assertions.*;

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
    void deveConverterISBN10ParaISBN13Canonico() {
        ObraM obraComISBN10 = new ObraM(
            "8535914846",
            "Dom Casmurro",
            "Machado de Assis",
            "Companhia das Letras",
            "Romance",
            1899
        );

        assertEquals("9788535914849", obraComISBN10.getIsbn());
    }

    @Test
    void naoDevePermitirISBNComDigitoVerificadorInvalido() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ObraM(
                "9788535914840",
                "Dom Casmurro",
                "Machado de Assis",
                "Companhia das Letras",
                "Romance",
                1899
            )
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
}
