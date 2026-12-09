package br.com.bibliotecarelembrar.Controle;
import java.time.LocalDate;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecarelembrar.Modelo.ClienteM;


class ClienteCTest{

    private ClienteC cliente;
    private EmpregadoC empregados;
    private BibliotecaC biblioteca;
    private EmprestimoC emprestimos;
    
    @Test   
    void deveCadastrarClienteComSucesso(){
        String entrada = String.join("\n",
            "03772709117",
            "Murilo",
            "67992782850",
            "09102005",
            "M"
        ) + "\n";

        Scanner sc = new Scanner(entrada);
        cliente.cadastrarCliente(sc);
        assertDoesNotThrow(() -> cliente.buscarClientePorCPF(new Scanner("037.727.091-17")));
    }

    private String CPFCliente = "03772709117";
    private String CPFClienteFormatado = "037.727.091-17";

    private String CPFEmpregado = "11122233344";
    private String CPFEmpregadoFormatado = "111.222.333-44";

    @BeforeEach
    void setUp(){
        biblioteca = new BibliotecaC();
        emprestimos = new EmprestimoC();
        empregados = new EmpregadoC();
        cliente = new ClienteC();
        String dados_cliente = String.join("\n",
            CPFCliente,
            "Murilo",
            "67992782850",
            "09102005",
            "M"
        ) + "\n";

        try (Scanner sc = new Scanner(dados_cliente)){
            cliente.cadastrarCliente(sc);
        }
        
        String dados_empregado = String.join("\n",
            CPFEmpregado,
            "Luiz",
            "67992956360",
            "21041973",
            "Bibliotecario",
            "M"
        ) + "\n";
        try (Scanner sc = new Scanner(dados_empregado)) {
            empregados.cadastrarEmpregado(sc);
        }

        String dados_livro = String.join("\n",
            "Dom Casmurro",
            "Machado de assis",
            "Romance",
            "2"
        ) + "\n";

        try(Scanner sc = new Scanner(dados_livro)){
            biblioteca.cadastrarLivro(sc);
        }
    }
    @Test    
    void atualizarCadastro(){
        String entrada = String.join("\n",
            CPFClienteFormatado,
            "5",
            "Murilo novo",
            "67992956360",
            "21041973",
            "M",
            "6"
        ) + "\n";
        Scanner sc = new Scanner(entrada);
        assertDoesNotThrow(() -> cliente.atualizarDadosCliente(sc));

        assertDoesNotThrow(() -> cliente.buscarClientePorCPF(new Scanner("037.727.091-17")));
        ClienteM atualizado = cliente.buscarPorCPF(CPFClienteFormatado);
        assertNotNull(atualizado);
        assertEquals("Murilo novo", atualizado.getNome());
        assertEquals("(67)99295-6360", atualizado.getTelefone());
        assertEquals(
            LocalDate.of(1973, 04, 21),
            atualizado.getNascimento()
        );
        assertEquals('M', atualizado.getSexo());
    }
    //Arrumar teste do remover e visualizar se realmente foi removido o cadastro
    @Test
    void removerereativarcadastrocomsucesso(){
        String remocao = String.join("\n",
            CPFClienteFormatado
        ) + "\n";
        assertNotNull(cliente.buscarPorCPF(CPFClienteFormatado));
        try(Scanner sc = new Scanner(remocao)){
        cliente.removerClientePorCPF(sc, emprestimos);
        }   
        assertNull(cliente.buscarPorCPF(CPFClienteFormatado));
        String reativar = String.join("\n",
            CPFClienteFormatado
        ) + "\n";
        try(Scanner sc = new Scanner(reativar)){
        cliente.reativarCadastro(sc);
        ClienteM reativado = cliente.buscarPorCPF(CPFClienteFormatado);
        assertNotNull(reativado);
        assertTrue(reativado.isAtivo());
        }
    }
}