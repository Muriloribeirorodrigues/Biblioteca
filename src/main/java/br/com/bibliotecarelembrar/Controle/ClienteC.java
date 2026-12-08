package main.java.br.com.bibliotecarelembrar.Controle;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import main.java.br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import main.java.br.com.bibliotecarelembrar.Modelo.ClienteM;
import main.java.br.com.bibliotecarelembrar.Modelo.EmprestimoM;
import main.java.br.com.bibliotecarelembrar.Modelo.Pessoa;
import main.java.br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class ClienteC {
    private final Map<String, ClienteM> clientes = new HashMap<>();

    public void cadastrarCliente(Scanner sc){

        String CPF = ValidadorM.lerCPF(sc, "CPF: ");
        
        ClienteM existente = clientes.get(CPF);

        if(existente != null){
            if(existente.isAtivo()){
                System.out.println("CPF cadastrado");
                return;
            }
            System.out.println("Existe um cadastro inativo com esse cpf");
            String resposta = ValidadorM.lerTextoSemNumero(sc, "Deseja reativar esse cadastro? (S/N)");

            if(resposta.equalsIgnoreCase("S")){
                existente.ativar();
                System.out.println("Cadastro reativado com sucesso");
            }
            else if(resposta.equalsIgnoreCase("N")){
                System.out.println("Operacao cancelada");
            }
            else{
                throw new IllegalArgumentException("Opcao invalida");
            }
            return;
        }

        String NomeCompleto = ValidadorM.lerTextoSemNumero(sc, "Nome: ");

        String telefone = ValidadorM.lerTelefone(sc, "Telefone: ");

        LocalDate nascimento = ValidadorM.lerData(sc, "Data de nascimento: ddmmaaaa");

        char sexo = ValidadorM.lerSexo(sc, "Digite M (Masculino) ou F (Feminino)");

        ClienteM novoCliente = new ClienteM(NomeCompleto, telefone, CPF, nascimento, sexo);

        clientes.put(novoCliente.getCPF(), novoCliente);

        System.out.println("Cliente cadastrado");
    }

    public void listarClientes() {
        if (semClientes()) {
            return;
        }
        List<ClienteM> ativos = clientes.values()
            .stream()
            .filter(ClienteM::isAtivo)
            .toList();
        Pessoa.listarPessoas(ativos);
    }

    public void buscarClientePorCPF(Scanner sc){
        if (semClientes()) {
            return;
        }
        String cpfFormatado = ValidadorM.lerCPF(sc, "Digite o CPF do cliente que deseja buscar: ");
        ClienteM encontrado = clientes.get(cpfFormatado);
        if(encontrado == null || !encontrado.isAtivo()){
            System.out.println("Cliente nao encontrado");
            return;
        }
        System.out.println(encontrado);
    }

    public ClienteM buscarPorCPF(String cpf){
        ClienteM cliente = clientes.get(cpf);
        if(cliente != null && cliente.isAtivo()){
            return cliente;
        }
        return null;
    }

    private ClienteM buscaClientesPorCPFIncluindoInativos(String cpf){
        return clientes.get(cpf);
    }

    public void removerClientePorCPF(Scanner sc, EmprestimoC emprestimos){
        if (semClientes()) {
            return;
        }
        String cpf = ValidadorM.lerCPF(sc, "Digite o cpf do cliente que deseja remover: ");
        ClienteM cliente = buscarPorCPF(cpf);
        if(cliente == null){
            System.out.println("Cliente nao encontrado");
                return;
            }
        if(emprestimos.possuiEmprestimosAtivos(cpf)){
            System.out.println("Cliente possui um emprestimo ativo e nao pode ser removido");
            return;
        }
        cliente.desativar();
        System.out.println("Cliente removido com sucesso!");
    }

    public void atualizarDadosCliente(Scanner sc){
        if (semClientes()) {
            return;
        }
        String cpfcliente = ValidadorM.lerCPF(sc,"Digite o CPF do cliente que deseja atualizar: ");
        ClienteM cliente = buscarPorCPF(cpfcliente);
            if(cliente == null){
                System.out.println("Cliente nao encontrado");
                return;
            }
            
        int opcao = 0;
        while (opcao != 6){
            System.out.println("1 - Atualizar nome do cliente");
            System.out.println("2 - Atualizar telefone do cliente");
            System.out.println("3 - Atualizar data de nascimento do cliente");
            System.out.println("4 - Atualizar sexo do cliente");
            System.out.println("5 - Atualizar tudo");
            System.out.println("6 - Voltar");
            opcao = ValidadorM.lerInt(sc,"Escolha uma opcao: ");

            switch(opcao){
                case 1 -> {cliente.setNome(ValidadorM.lerTextoSemNumero(sc, "Digite o novo nome do cliente: "));
                    System.out.println("Alteracao feita com sucesso");
                }
                case 2 -> {cliente.setTelefone(ValidadorM.lerTelefone(sc, "Digite o novo telefone do cliente: "));
                    System.out.println("Alteracao feita com sucesso");
                }
                case 3 -> {cliente.setNascimento(ValidadorM.lerData(sc, "Digite a nova data de nascimento do cliente: "));
                    System.out.println("Alteracao feita com sucesso");
                }
                case 4 -> {cliente.setSexo(ValidadorM.lerSexo(sc, "Digite o novo sexo do cliente: "));
                    System.out.println("Alteracao feita com sucesso");
                }
                case 5 -> {
                    cliente.setNome(ValidadorM.lerTextoSemNumero(sc, "Digite o novo nome do cliente: "));
                    cliente.setTelefone(ValidadorM.lerTelefone(sc, "Digite o novo telefone do cliente: "));
                    cliente.setNascimento(ValidadorM.lerData(sc, "Digite a nova data de nascimento do cliente: "));
                    cliente.setSexo(ValidadorM.lerSexo(sc, "Digite o novo sexo do cliente: "));
                    System.out.println("Alteracao feita com sucesso");
                }
                case 6 -> System.out.println("Voltar");
                default -> System.out.println("Opcao invalida");
            }
        }
    } 
    public void devolverLivro(EmprestimoC emprestimos, Scanner sc){
        boolean emprestimoAtivo = false;
        for(EmprestimoM emprestimo : emprestimos.getVetEmprestimo()){
            if(emprestimo.isAtivo()){
                emprestimoAtivo = true;
                break;
            }
        }
        if(!emprestimoAtivo){
            System.out.println("Não ha emprestimos pendentes");
            return;
        }
        String cpfFormatado = ValidadorM.lerCPF(sc, "Digite o CPF do cliente que deseja devolver o livro: ");
        String nomelivro = ValidadorM.lerTextoObrigatorio(sc, "Digite o nome do livro que deseja devolver: ");
        for(EmprestimoM emprestimo :  emprestimos.getVetEmprestimo()){
            if(emprestimo.isAtivo() && emprestimo.getCliente().getCPF().equals(cpfFormatado) && emprestimo.getLivro().getNomeDoLivro().equalsIgnoreCase(nomelivro)){
                emprestimo.devolver();
                BibliotecaM livro = emprestimo.getLivro();
                livro.devolverExemplar();
                if(emprestimo.estaAtrasado()){
                    System.out.println("Livro devolvido com atraso de " + emprestimo.diasDeAtraso() + " dias");
                }
                else{
                    System.out.println("Livro devolvido dentro do prazo");
                }
                System.out.println("Livro devolvido com sucesso.");
                return;
            }
        }
        System.out.println("Emprestimo nao encontrado para esse cliente");
    }
    public void consultarEmprestimosAtivosPorCPF(EmprestimoC emprestimos, Scanner sc){
        if (semClientes()) {
            return;
        }
        if(emprestimos.getVetEmprestimo().isEmpty()){
            System.out.println("Não ha emprestimos registrados");
            return;
        }
        String cpfFormatado = ValidadorM.lerCPF(sc, "Digite o cpf que deseja consultar emprestimos");
        int encontrado = 0;
        for(EmprestimoM emprestimo : emprestimos.getVetEmprestimo()) {
            if (emprestimo.getCliente().getCPF().equals(cpfFormatado) && emprestimo.isAtivo()) {
                System.out.println(emprestimo);
                encontrado++;
            }
        }
        if (encontrado == 0) {
            System.out.println("Nao existe emprestimo para o CPF informado.");
        }
    }
    public void consultarHistoricoDeEmprestimoPorCPF(EmprestimoC emprestimos, Scanner sc){
        if (SemEmprestimo(emprestimos)){
            return;
        }
        String cpfFormatado = ValidadorM.lerCPF(sc, "Digite o cpf que deseja consultar emprestimos");
        int encontrado = 0;
        for(EmprestimoM emprestimo : emprestimos.getVetEmprestimo()) {
            if (emprestimo.getCliente().getCPF().equals(cpfFormatado)) {
                System.out.println(emprestimo);
                encontrado++;
            }
        }
        if(encontrado == 0){
        System.out.println("Nao existe emprestimo para o CPF informado.");
        }
    }
    public void consultarEmprestimoPorCPF(EmprestimoC emprestimos, Scanner sc){
        if(SemEmprestimo(emprestimos)){
            return;
        }
        int opcao = 0;
        while(opcao !=3){
            System.out.println("1 - Listar emprestimos ativos de um cpf");
            System.out.println("2 - Listar historico de emprestimos de um cpf");
            System.out.println("3 - Voltar");

            opcao = ValidadorM.lerInt(sc,"Escolha uma opcao: ");
            switch(opcao){
                case 1 -> consultarEmprestimosAtivosPorCPF(emprestimos, sc);
                case 2 -> consultarHistoricoDeEmprestimoPorCPF(emprestimos, sc);
                case 3 -> System.out.println("Voltar");
                default -> System.out.println("Opcao invalida");
            }
        }
    }
    private boolean SemEmprestimo(EmprestimoC emprestimos) {

    if (emprestimos.getVetEmprestimo().isEmpty()) {
            System.out.println("Sem emprestimos realizados");
            return true;
        }

        return false;
    }   
    private boolean semClientes(){
        for(ClienteM cliente : clientes.values()){
            if(cliente.isAtivo()){
                return false;
            }
        }
        System.out.println("Sem clientes ativos");
        return true;
    }
    public void reativarCadastro(Scanner sc){
        boolean encontrou = false;
        for(ClienteM cliente : clientes.values()){
            if(!cliente.isAtivo()){
                System.out.println(cliente);
                encontrou = true;
            }
        }
        if(!encontrou){
            System.out.println("Nao existem clientes inativos");
            return;
        }
        String cpf = ValidadorM.lerCPF(sc, "Digite o cpf que deseja reativar");
        ClienteM cliente = clientes.get(cpf);
        if(cliente == null){
            System.out.println("Nao existe esse CPF no sistema");
            return;
        }
        if (cliente.isAtivo()) {
            System.out.println("Cliente ja esta ativo");
            return;
        }
        cliente.ativar();

        System.out.println("Cliente reativado com sucesso");
    }
}