package br.com.bibliotecarelembrar.Controle;
import java.util.Scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


class EmprestimoFluxoTest{

    private ClienteC cliente;
    private EmpregadoC empregados;
    private BibliotecaC biblioteca;
    private EmprestimoC emprestimos;

    private final String CPFCliente = "03772709117";
    private final String CPFClienteFormatado = "037.727.091-17";

    private final String CPFEmpregado = "11122233344";
    private final String CPFEmpregadoFormatado = "111.222.333-44";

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
    void registrarEmprestimoEConsultarEmprestimosComSucesso(){
        String dados_emprestimos = String.join("\n",
            CPFEmpregadoFormatado,
            "Dom Casmurro",
            CPFClienteFormatado
        ) + "\n";
        try(Scanner sc = new Scanner(dados_emprestimos)){
            empregados.emprestarLivros(biblioteca, cliente, emprestimos, sc);
        }
        String visualizar = String.join("\n",
        "1",    
        CPFClienteFormatado,
        "2",
        CPFClienteFormatado,
        "3"
        ) + "\n";
        try(Scanner sc = new Scanner(visualizar)){
            cliente.consultarEmprestimoPorCPF(emprestimos, sc);
        }
    }
    
    @Test
    void devolverLivroConsultarEmprestimosAtivosEHistoricoDeEmprestimosComSucesso(){
        String visualizar = String.join("\n",
        "1",    
        CPFClienteFormatado,
        "2",
        CPFClienteFormatado,
        "3"
        ) + "\n";
        try(Scanner sc = new Scanner(visualizar)){
            cliente.consultarEmprestimoPorCPF(emprestimos, sc);
        }
        String devolucao = String.join("\n",
            CPFClienteFormatado,
            "Dom Casmurro"
        ) + "\n";
        try(Scanner sc = new Scanner(devolucao)){
            cliente.devolverLivro(emprestimos, sc);
        }
        try(Scanner sc = new Scanner(visualizar)){
            cliente.consultarEmprestimoPorCPF(emprestimos, sc);
        }
    }
}
