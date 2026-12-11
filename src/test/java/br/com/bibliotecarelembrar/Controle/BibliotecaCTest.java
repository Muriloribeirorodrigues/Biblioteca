package br.com.bibliotecarelembrar.Controle;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecarelembrar.Modelo.BibliotecaM;

public class BibliotecaCTest {
    private BibliotecaC biblioteca;
    private EmprestimoC emprestimos;
    @BeforeEach
    void setUp(){
        biblioteca = new BibliotecaC();
        emprestimos = new EmprestimoC();
        
        String dados_livro = String.join("\n",
            "Dom Casmurro",
            "Machado de assis",
            "Romance",
            "2"
        ) + "\n";

        Scanner sc = new Scanner(dados_livro);
        biblioteca.cadastrarLivro(sc);
    }
    
    @Test
    void cadastrarLivro(){
        String dados_livro = String.join("\n",
            "Pequeno principe",
            "Antoine",
            "Fabula",
            "0"
        ) + "\n";

        Scanner sc = new Scanner(dados_livro);
        biblioteca.cadastrarLivro(sc);
    }
    @Test
    void alterarTudoEMostrarAlteracao(){
        String alteracao = String.join("\n",
            "4",
            "Dom Casmurro",
            "Livro de acao proprio",
            "Eu",
            "Acao",
            "5"
        )+ "\n";
        try(Scanner sc = new Scanner(alteracao)){
            biblioteca.atualizarDadosLivro(sc, emprestimos);
        }
        try(Scanner sc = new Scanner("Livro de acao proprio")){
            biblioteca.buscarLivro(sc);
        }
        biblioteca.listarLivro();
        BibliotecaM atualizado = biblioteca.buscarPorNome("Livro de acao proprio");
        assertNotNull(atualizado);
        assertEquals("Eu", atualizado.getAutor());
        assertEquals("Acao", atualizado.getGenero());
    }
    @Test
    void removerLivroEFazerABuscaDele(){
        try(Scanner sc = new Scanner("Dom Casmurro")){
            biblioteca.buscarLivro(sc);
        }
        String remocao = String.join("\n",
            "Dom Casmurro"
        ) + "\n";
        try(Scanner sc = new Scanner(remocao)){
            biblioteca.removeLivro(sc, emprestimos);
            assertNull(biblioteca.buscarPorNome("Dom Casmurro"));
        }
    }
    @Test
    void aumentarEDiminuirQuantidadeDeUmLivro(){
        String aumentar = String.join("\n",
            "Dom Casmurro",
            "1",
            "10"
        ) + "\n";
        BibliotecaM livro = biblioteca.buscarPorNome("Dom Casmurro");
        try(Scanner sc = new Scanner(aumentar)){
            biblioteca.alterarEstoque(sc);
            assertEquals(12, livro.getQuantidade());
        }
        try(Scanner sc = new Scanner("Dom Casmurro")){
            biblioteca.buscarLivro(sc);
        }
        String diminuir = String.join("\n",
            "Dom Casmurro",
            "2",
            "5"
        ) + "\n";
        try(Scanner sc = new Scanner(diminuir)){
            biblioteca.alterarEstoque(sc);
            assertEquals(7, livro.getQuantidade());
        }
        try(Scanner sc = new Scanner("Dom Casmurro")){
            biblioteca.buscarLivro(sc);
        }
    }
    @Test
    void diminuirComValorAbaixoDe0(){
        
        String diminuir = String.join("\n",
            "Dom Casmurro",
            "2",
            "3"
        ) + "\n";
        try(Scanner sc = new Scanner(diminuir)){
            IllegalStateException exception = assertThrows(IllegalStateException.class,() ->  biblioteca.alterarEstoque(sc));
            assertEquals("Estoque insuficiente", exception.getMessage());
        }
    }
    @Test
    void listarLivroPorAutorEGenero(){
        String lista = String.join("\n",
            "1",
            "Romance",
            "2",
            "Machado de Assis",
            "3"
        ) + "\n";
        try(Scanner sc = new Scanner(lista)){
            biblioteca.listarLivroPor(sc);
        }
    }
}
