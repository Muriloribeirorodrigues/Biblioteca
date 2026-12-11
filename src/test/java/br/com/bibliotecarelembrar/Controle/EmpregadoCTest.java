package br.com.bibliotecarelembrar.Controle;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecarelembrar.Modelo.EmpregadoM;

public class EmpregadoCTest {
    private EmpregadoC empregados;
    private EmprestimoC emprestimos;
    
    @Test   
    void deveCadastrarClienteComSucesso(){
        String entrada = String.join("\n",
            "333.444.555-66",
            "Sandra",
            "67992594847",
            "21101976",
            "Atendente",
            "F"
        ) + "\n";

        Scanner sc = new Scanner(entrada);
        empregados.cadastrarEmpregado(sc);
        assertDoesNotThrow(() -> empregados.buscarEmpregado(new Scanner("333.444.555-66")));
    }

    private final String CPFEmpregado = "11122233344";
    private final String CPFEmpregadoFormatado = "111.222.333-44";

    @BeforeEach
    void setUp(){
        empregados = new EmpregadoC();
        emprestimos = new EmprestimoC();
        String dados_empregado = String.join("\n",
            CPFEmpregado,
            "Murilo",
            "67992782850",
            "09102005",
            "Bibliotecario",
            "M"
        ) + "\n";

        try (Scanner sc = new Scanner(dados_empregado)){
            empregados.cadastrarEmpregado(sc);
        }
    }
    @Test
    void atualizarCadastroEConferirAtualizacao(){
        String entrada = String.join("\n",
            CPFEmpregadoFormatado,
            "6",
            "Murilo Novo",
            "67992956360",
            "21082010",
            "M",
            "Bibliotecario",
            "7"
        ) + "\n";
        try(Scanner sc = new Scanner(entrada)){
            empregados.atualizarDadosEmpregado(sc);
        }
        assertDoesNotThrow(() -> empregados.buscarEmpregado(new Scanner("111.222.333-44")));
        empregados.listarEmpregado();
        try(Scanner sc = new Scanner(CPFEmpregadoFormatado)){
            empregados.buscarEmpregado(sc);
        }
    }
    @Test
    void removerEReativarCadastro(){
        String remocao = String.join("\n",
            CPFEmpregadoFormatado
        ) + "\n";
        assertNotNull(empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado));
        try(Scanner sc = new Scanner(remocao)){
        empregados.removeEmpregado(sc, emprestimos);
        assertNull(empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado));
        }   
        String reativar = String.join("\n",
            CPFEmpregadoFormatado
        ) + "\n";
        try(Scanner sc = new Scanner(reativar)){
        empregados.reativarCadastro(sc);
        EmpregadoM reativado = empregados.buscarEmpregadoPorCPF(CPFEmpregadoFormatado);
        assertNotNull(reativado);
        assertTrue(reativado.isAtivo());
        }
    }
}
