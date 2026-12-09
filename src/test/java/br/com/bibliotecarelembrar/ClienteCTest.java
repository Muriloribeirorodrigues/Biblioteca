package br.com.bibliotecarelembrar.Controle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.bibliotecarelembrar.Controle.*;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ClienteCTest{

    private ClienteC cliente;

    @BeforeEach
        void setUp(){
            cliente = new ClienteC();
        }
    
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
        clienteM salvo = cliente.buscarPorCPF("03772709117");
        assertNotNull(salvo);
        assertEquals("Murilo", salvo.getNomeCompleto());
        assertTrue(salvo.isAtivo);
    }
}