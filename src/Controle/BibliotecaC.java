package Controle;
import BibliotecaM.*;
import java.util.ArrayList;
import java.util.Scanner;

public class BibliotecaC {
    private ArrayList<Livro> vetBiblioteca;

    public ArrayList<Livro> getVetBiblioteca() {
        return vetBiblioteca;
    }
    
    public BibliotecaC(){
        vetBiblioteca = new ArrayList<Livro>();
    }

    public void cadastrarLivro(Scanner sc){
        String NomeDoLivro = ValidadorM.lerTextoObrigatorio(sc, "Nome do Livro: ");
        if(buscarPorNome(NomeDoLivro) != null){
            System.out.println("Nome de livro ja existente");
            return;
        }

        String Autor = ValidadorM.lerTextoSemNumero(sc, "Autor: ");

        String Genero = ValidadorM.lerTextoSemNumero(sc, "Genero: ");

        System.out.println("Quantidade: ");
        int Quantidade = ValidadorM.lerInt(sc);

        Livro novolivro = new Livro(NomeDoLivro, Autor, Genero, Quantidade);

        vetBiblioteca.add(novolivro);

        System.out.println("Livro cadastrado");
    }
    public void listarLivro(){
        if(semLivro()){
            return;
        }
        for (Livro biblioteca : vetBiblioteca){
            biblioteca.printBiblioteca();
        }
    }
    public void buscarLivro(Scanner sc){
        if(semLivro()){
            return;
        }
        String nomeLivro = ValidadorM.lerTextoObrigatorio(sc,"Digite o nome do livro que deseja buscar: ");
        for (Livro livro : vetBiblioteca) {
            if (livro.getNomeDoLivro().equalsIgnoreCase(nomeLivro)) {
                livro.printBiblioteca();
                return;
            }
        }
        System.out.println("Livro não encontrado.");
    }
    public Livro buscarPorNome(String NomeDoLivro){
        for (Livro livro : vetBiblioteca) {
            if (livro.getNomeDoLivro().equalsIgnoreCase(NomeDoLivro)) {
                return livro;
            }
        }
        return null;
    }   
    public void removeLivro(Scanner sc, EmprestimoC emprestimos){
        if(semLivro()){
            return;
        }
        String Nomelivro = ValidadorM.lerTextoObrigatorio(sc, "Digite o nome do livro que deseja remover: ");
        Livro livro = buscarPorNome(Nomelivro);

        if(livro == null){
            System.out.println("Livro nao encontrado");
            return;
        }

        if(emprestimos.possuiEmprestimoAtivoLivro(livro)){
            System.out.println("Livro possui emprestimo em andamento e nao pode ser removido");
            return;
        }

        vetBiblioteca.remove(livro);
        System.out.println("Livro removido com sucesso");
        
    }
    public void atualizarDadosLivro(Scanner sc, EmprestimoC emprestimos){
        if(semLivro()){
            return;
        }
        int opcao = 0;
        while(opcao != 5){
            System.out.println("1 - Alterar nome de um livro");
            System.out.println("2 - Alterar autor de um livro");
            System.out.println("3 - Alterar genero de um livro");
            System.out.println("4 - Alterar tudo");
            System.out.println("5 - Voltar");
            opcao = ValidadorM.lerInt(sc);

            switch(opcao){
                case 1 -> alterarNome(sc, emprestimos);
                case 2 -> alterarAutor(sc);
                case 3 -> alterarGenero(sc);
                case 4 -> alterarTudo(sc, emprestimos);
                case 5 -> System.out.println("Voltar");
                default -> System.out.println("Opcao invalida");
            }
        }
    }
    public void alterarEstoque(Scanner sc){
        if(semLivro()){
            return;
        }
        String nomeLivro = ValidadorM.lerTextoObrigatorio(sc, "Qual o nome do livro que precisa de alteração de estoque: ");
        for (Livro livro : vetBiblioteca){
            if (livro.getNomeDoLivro().equalsIgnoreCase(nomeLivro)){
                int opcao = 0;
                while (opcao != 3){
                    System.out.println("Qual ação foi executada: ");
                    System.out.println("1-Aumentar numero de Livro no estoque");
                    System.out.println("2-Diminuir numero de Livro no estoque");
                    System.out.println("3-Voltar");
                    
                    opcao = ValidadorM.lerInt(sc);

                    switch(opcao){
                        case 1 -> {System.out.println("Quanto Livro deseja adicionar? ");
                            int quantidadeAdicional = ValidadorM.lerInt(sc);
                            livro.setQuantidade(livro.getQuantidade() + quantidadeAdicional);
                            System.out.println("Foram adicionados " + quantidadeAdicional + " do livro " + livro.getNomeDoLivro() + " , totalizando " + livro.getQuantidade());
                            return;
                        }
                        case 2 -> {System.out.println("Quantos Livro deseja retirar? ");
                            int quantidadeRetirada = ValidadorM.lerInt(sc) ;
                            if (quantidadeRetirada > livro.getQuantidade()){
                                System.out.println("Estoque insuficiente. Só há " + livro.getQuantidade() + " unidade no estoque.");
                                return;
                            }
                            else{
                                livro.setQuantidade(livro.getQuantidade() - quantidadeRetirada);
                                System.out.println("Foram retirados " + quantidadeRetirada + " do livro " + livro.getNomeDoLivro() + " , restando " + livro.getQuantidade());
                                return;
                            }
                        }
                        case 3 -> {
                            System.out.println("Voltar");
                            return;
                                    }
                        default -> System.out.println("Opcao invalida");
                    }
                }
            }
        }
        System.out.println("Livro nao encontrado");
    }
    public void listarLivroPorGenero(Scanner sc){
        if(semLivro()){
            return;
        }
        System.out.println("Generos disponiveis:");
        for(Livro livro : vetBiblioteca){
            System.out.println("- " + livro.getGenero());
        }
        String genero = ValidadorM.lerTextoSemNumero(sc, "Digite o gênero que deseja listar os Livro: ");
        int encontrado = 0;
        for (Livro livro : vetBiblioteca){
            if(livro.getGenero().equalsIgnoreCase(genero)){
                livro.printBiblioteca();
                encontrado++;
            }
        }
        if(encontrado==0){
            System.out.println("Nao existe livro cadastrado com esse genero");
        }
    }
    public void listarLivroPorAutor(Scanner sc){
        if(semLivro()){
            return;
        }
        System.out.println("Autores disponiveis: ");
        for(Livro livro : vetBiblioteca){
            System.out.println("- " + livro.getAutor());
        }
        String autor = ValidadorM.lerTextoSemNumero(sc, "Digite o autor que deseja listar os Livro: ");
        int encontrado = 0;
        for (Livro livro : vetBiblioteca){
            if(livro.getAutor().equalsIgnoreCase(autor)){
                livro.printBiblioteca();
                encontrado++;
            }
        }
        if(encontrado==0){
            System.out.println("Nao existe livro cadastrado com esse genero");
        }
    }
    public void listarLivroPor(Scanner sc){
        if(semLivro()){
            return;
        }
        int opcao = 0;
        while(opcao!=3){
            System.out.println("1-Listar Livro por genero");
            System.out.println("2-Listar Livro por autor");
            System.out.println("3-Voltar");
            opcao = ValidadorM.lerInt(sc);
            switch(opcao){
                case 1 -> listarLivroPorGenero(sc);
                case 2 -> listarLivroPorAutor(sc);
                case 3 -> System.out.println("Voltando ao menu principal");
                default -> System.out.println("Opcao invalida");
            }
        }
    }
    private boolean semLivro(){
        if (vetBiblioteca.isEmpty()){
            System.out.println("Sem Livro no estoque");
            return true;
        }
        return false;
    }
    public void alterarNome(Scanner sc, EmprestimoC emprestimos){
        String nomelivro = ValidadorM.lerTextoObrigatorio(sc, "Digite o nome do livro que deseja alterar: ");
        Livro livro = buscarPorNome(nomelivro);
        if (livro == null){
            System.out.println("Livro nao cadastrado no estoque");
            return;
        }
        String novonome = ValidadorM.lerTextoObrigatorio(sc, "Digite o novo nome do livro: ");
        if(emprestimos.possuiEmprestimoAtivoLivro(livro)){
            System.out.println("Livro esta emprestado no momento e nao pode ter seu nome alterado");
            return;
        }
        Livro existente = buscarPorNome(novonome);
        if (existente != null && existente != livro){
            System.out.println("Ja existe outro livro com esse nome");
            return;
        }
        livro.SetNomeDoLivro(novonome);
        System.out.println("Alteracao feita com sucesso");
    }
    public void alterarAutor(Scanner sc){
        String nomelivro = ValidadorM.lerTextoObrigatorio(sc, "Digite o nome do livro que deseja alterar: ");
        for (Livro livro : vetBiblioteca){
            if (livro.getNomeDoLivro().equalsIgnoreCase(nomelivro)){
                String novoautor = ValidadorM.lerTextoSemNumero(sc, "Digite o novo nome do autor: ");
                livro.SetAutor(novoautor);
                System.out.println("Alteracao feita com sucesso");
                return;
            }
        }
        System.out.println("Livro nao cadastrado no estoque");
    }
    public void alterarGenero(Scanner sc){
        String nomelivro = ValidadorM.lerTextoObrigatorio(sc, "Digite o nome do livro que deseja alterar: ");
        for (Livro livro : vetBiblioteca){
            if (livro.getNomeDoLivro().equalsIgnoreCase(nomelivro)){
                String novogenero = ValidadorM.lerTextoSemNumero(sc, "Digite o novo nome do genero: ");
                livro.SetGenero(novogenero);
                System.out.println("Alteracao feita com sucesso");
                return;
            }
        }
        System.out.println("Livro nao cadastrado no estoque");
    }
    public void alterarTudo(Scanner sc, EmprestimoC emprestimos){
        String nomelivro = ValidadorM.lerTextoObrigatorio(sc, "Digite o nome do livro que deseja alterar: ");
        Livro livro = buscarPorNome(nomelivro);
        if (livro == null){
            System.out.println("Livro nao cadastrado no estoque");
            return;
        }
        String novonome = ValidadorM.lerTextoObrigatorio(sc, "Digite o novo nome do livro: ");
        Livro existente = buscarPorNome(novonome);
        if (existente != null && existente != livro){
        System.out.println("Ja existe outro livro com esse nome");
        return;
        }
        if(emprestimos.possuiEmprestimoAtivoLivro(livro)){
            System.out.println("Livro esta emprestado no momento e nao pode ter seu nome alterado");
            return;
        }
        livro.SetNomeDoLivro(novonome);
        String novoautor = ValidadorM.lerTextoSemNumero(sc, "Digite o novo nome do autor: ");
        livro.SetAutor(novoautor);
        String novogenero = ValidadorM.lerTextoSemNumero(sc, "Digite o novo nome do genero: ");
        livro.SetGenero(novogenero);
        System.out.println("Digite a nova quantidade do livro no estoque");
        int novaquantidade = ValidadorM.lerInt(sc);
        livro.setQuantidade(novaquantidade);
        System.out.println("Alteracao feita com sucesso");
        } 
}


