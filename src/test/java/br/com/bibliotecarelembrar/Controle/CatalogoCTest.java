package br.com.bibliotecarelembrar.Controle;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.ExemplarM;
import br.com.bibliotecarelembrar.Modelo.ObraM;

class CatalogoCTest {

    private CatalogoC catalogo;
    private EmprestimoC emprestimos;

    private BibliotecaM biblioteca1;
    private BibliotecaM biblioteca2;

    private final String ISBN = "9788535914849";

    @BeforeEach
    void setUp() {

        catalogo = new CatalogoC();
        emprestimos = new EmprestimoC();

        biblioteca1 = new BibliotecaM(
            "BIB001",
            "Biblioteca Central",
            "Rua A",
            "08:00 às 18:00"
        );

        biblioteca2 = new BibliotecaM(
            "BIB002",
            "Biblioteca Universitaria",
            "Rua B",
            "09:00 às 17:00"
        );
    }

    private void cadastrarObra(BibliotecaM biblioteca) {

        String entrada = String.join("\n",
            ISBN,
            "Dom Casmurro",
            "Machado de Assis",
            "Companhia das Letras",
            "Romance",
            "1899"
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            catalogo.cadastrarObra(sc, biblioteca);
        }
    }

    private void cadastrarExemplar(
        BibliotecaM biblioteca,
        String tombo,
        String localizacao
    ) {

        String entrada = String.join("\n",
            ISBN,
            tombo,
            localizacao
        ) + "\n";

        try (Scanner sc = new Scanner(entrada)) {
            catalogo.cadastrarExemplar(sc, biblioteca);
        }
    }

    @Test
    void deveCadastrarObraComSucesso() {

        cadastrarObra(biblioteca1);

        ObraM obra = catalogo.buscarPorISBN(ISBN, biblioteca1);

        assertNotNull(obra);
        assertEquals("Dom Casmurro", obra.getNomeDoLivro());
        assertEquals("Machado de Assis", obra.getAutor());
        assertEquals(1899, obra.getAnoPublicacao());
        assertEquals(1, catalogo.getVetObras(biblioteca1).size());
    }

    @Test
    void naoDeveCadastrarDuasObrasComMesmoISBNNaMesmaBiblioteca() {

        cadastrarObra(biblioteca1);
        cadastrarObra(biblioteca1);

        assertEquals(1, catalogo.getVetObras(biblioteca1).size());
    }

    @Test
    void devePermitirCadastrarMesmoISBNEmBibliotecasDiferentes() {

        cadastrarObra(biblioteca1);
        cadastrarObra(biblioteca2);

        assertEquals(1, catalogo.getVetObras(biblioteca1).size());
        assertEquals(1, catalogo.getVetObras(biblioteca2).size());

        assertNotNull(catalogo.buscarPorISBN(ISBN, biblioteca1));
        assertNotNull(catalogo.buscarPorISBN(ISBN, biblioteca2));

        assertNotSame(
            catalogo.buscarPorISBN(ISBN, biblioteca1),
            catalogo.buscarPorISBN(ISBN, biblioteca2)
        );
    }

    @Test
    void deveCadastrarExemplarAssociadoAObraEBiblioteca() {

        cadastrarObra(biblioteca1);
        cadastrarExemplar(biblioteca1, "EX001", "Estante A");

        ExemplarM exemplar =
            catalogo.buscarExemplarPorTombo("EX001", biblioteca1);

        assertNotNull(exemplar);
        assertEquals("EX001", exemplar.getTombo());
        assertEquals("Estante A", exemplar.getLocalizacao());

        assertSame(
            catalogo.buscarPorISBN(ISBN, biblioteca1),
            exemplar.getObra()
        );

        assertSame(biblioteca1, exemplar.getBiblioteca());
    }

    @Test
    void naoDeveCadastrarTomboDuplicadoNaMesmaBiblioteca() {

        cadastrarObra(biblioteca1);

        cadastrarExemplar(biblioteca1, "EX001", "Estante A");
        cadastrarExemplar(biblioteca1, "EX001", "Estante B");

        assertEquals(1, catalogo.getVetExemplares(biblioteca1).size());

        assertEquals(
            "Estante A",
            catalogo.buscarExemplarPorTombo("EX001", biblioteca1).getLocalizacao()
        );
    }

    @Test
    void devePermitirMesmoTomboEmBibliotecasDiferentes() {

        cadastrarObra(biblioteca1);
        cadastrarObra(biblioteca2);

        cadastrarExemplar(biblioteca1, "EX001", "Estante A");
        cadastrarExemplar(biblioteca2, "EX001", "Estante B");

        assertEquals(1, catalogo.getVetExemplares(biblioteca1).size());
        assertEquals(1, catalogo.getVetExemplares(biblioteca2).size());

        assertEquals(
            "Estante A",
            catalogo.buscarExemplarPorTombo("EX001", biblioteca1).getLocalizacao()
        );

        assertEquals(
            "Estante B",
            catalogo.buscarExemplarPorTombo("EX001", biblioteca2).getLocalizacao()
        );
    }

    @Test
    void naoDeveCadastrarExemplarDeObraInexistente() {

        String entrada = "1111111111111\nEX001\nEstante A\n";

        try (Scanner sc = new Scanner(entrada)) {
            catalogo.cadastrarExemplar(sc, biblioteca1);
        }

        assertTrue(catalogo.getVetExemplares(biblioteca1).isEmpty());
    }

    @Test
    void deveListarSomenteExemplaresDisponiveis() {

        cadastrarObra(biblioteca1);

        cadastrarExemplar(biblioteca1, "EX001", "Estante A");
        cadastrarExemplar(biblioteca1, "EX002", "Estante B");

        catalogo.buscarExemplarPorTombo("EX001", biblioteca1)
            .emprestarExemplar();

        assertEquals(
            1,
            catalogo.listarExemplaresDisponiveis(biblioteca1).size()
        );

        assertEquals(
            "EX002",
            catalogo.listarExemplaresDisponiveis(biblioteca1).get(0).getTombo()
        );
    }

    @Test
    void deveAtualizarLocalizacaoDoExemplar() {

        cadastrarObra(biblioteca1);
        cadastrarExemplar(biblioteca1, "EX001", "Estante A");

        String entrada = "EX001\nEstante C\n";

        try (Scanner sc = new Scanner(entrada)) {
            catalogo.atualizarLocalizacaoExemplar(sc, biblioteca1);
        }

        assertEquals(
            "Estante C",
            catalogo.buscarExemplarPorTombo("EX001", biblioteca1).getLocalizacao()
        );
    }

    @Test
    void deveRetirarExemplarDisponivelDeCirculacao() {

        cadastrarObra(biblioteca1);
        cadastrarExemplar(biblioteca1, "EX001", "Estante A");

        try (Scanner sc = new Scanner("EX001\n")) {
            catalogo.retirarExemplar(sc, biblioteca1, emprestimos);
        }

        ExemplarM exemplar =
            catalogo.buscarExemplarPorTombo("EX001", biblioteca1);

        assertNotNull(exemplar);
        assertFalse(exemplar.isAtivo());
        assertFalse(exemplar.isDisponivel());
    }

    @Test
    void deveRemoverObraESeusExemplaresSemEmprestimosAtivos() {

        cadastrarObra(biblioteca1);
        cadastrarExemplar(biblioteca1, "EX001", "Estante A");

        try (Scanner sc = new Scanner(ISBN)) {
            catalogo.removerObra(sc, biblioteca1, emprestimos);
        }

        assertNull(catalogo.buscarPorISBN(ISBN, biblioteca1));
        assertNull(catalogo.buscarExemplarPorTombo("EX001", biblioteca1));
    }

    @Test
    void removerObraDeUmaBibliotecaNaoDeveAlterarOutra() {

        cadastrarObra(biblioteca1);
        cadastrarObra(biblioteca2);

        cadastrarExemplar(biblioteca1, "EX001", "Estante A");
        cadastrarExemplar(biblioteca2, "EX001", "Estante B");

        try (Scanner sc = new Scanner(ISBN)) {
            catalogo.removerObra(sc, biblioteca1, emprestimos);
        }

        assertNull(catalogo.buscarPorISBN(ISBN, biblioteca1));
        assertNotNull(catalogo.buscarPorISBN(ISBN, biblioteca2));

        assertNull(catalogo.buscarExemplarPorTombo("EX001", biblioteca1));
        assertNotNull(catalogo.buscarExemplarPorTombo("EX001", biblioteca2));
    }
}
