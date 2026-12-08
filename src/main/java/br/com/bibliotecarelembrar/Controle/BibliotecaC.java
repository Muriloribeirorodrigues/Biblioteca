package main.java.br.com.bibliotecarelembrar.Controle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import main.java.br.com.bibliotecarelembrar.Modelo.*;

public class BibliotecaC {
    private ArrayList<BibliotecaM> vetBiblioteca;

    public List<BibliotecaM> getVetBiblioteca() {
        return Collections.unmodifiableList(vetBiblioteca);
    }
    
    public BibliotecaC(){
        vetBiblioteca = new ArrayList<BibliotecaM>();
    }

    public void cadastrarLivro(Scanner sc){
        String NomeDoLivro = ValidadorM.lerTextoObrigatorio(sc, "Nome do Livro: ");
        if(buscarPorNome(NomeDoLivro) != null){
            System.out.println("Nome de livro ja existente");
            return;
        }

        String Autor = ValidadorM.lerTextoSemNumero(sc, "Autor: ");

        String Genero = ValidadorM.lerTextoSemNumero(sc, "Genero: ");

        int Quantidade = ValidadorM.lerInt(sc,"Quantidade: ");

        BibliotecaM novolivro = new BibliotecaM(NomeDoLivro, Autor, Genero, Quantidade);

        vetBiblioteca.add(novolivro);

        System.out.println("Livro cadastrado");
    }
    public void listarLivro(){
        if(semLivro()){
            return;
        }
        for (BibliotecaM biblioteca : vetBiblioteca){
            biblioteca.printBiblioteca();
        }
    }
    public void buscarLivro(Scanner sc){
        if(semLivro()){
            return;
        }
        String nomeLivro = ValidadorM.lerTextoObrigatorio(sc,"Digite o nome do livro que deseja buscar: ");
        for (BibliotecaM livro : vetBiblioteca) {
            if (livro.getNomeDoLivro().equalsIgnoreCase(nomeLivro)) {
                livro.printBiblioteca();
                return;
            }
        }
        System.out.println("Livro não encontrado.");
    }
    public BibliotecaM buscarPorNome(String NomeDoLivro){
        for (BibliotecaM livro : vetBiblioteca) {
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
        BibliotecaM livro = buscarPorNome(Nomelivro);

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
            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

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
        System.out.println("Livros cadastrados:");
        for (BibliotecaM livro : vetBiblioteca){
            System.out.println("- " + livro.getNomeDoLivro() + " (estoque: " + livro.getQuantidade() + ")");
            }
        String nomeLivro = ValidadorM.lerTextoObrigatorio(sc, "Qual o nome do livro que precisa de alteração de estoque: ");
        for (BibliotecaM livro : vetBiblioteca){
            if (livro.getNomeDoLivro().equalsIgnoreCase(nomeLivro)){
                int opcao = 0;
                while (opcao != 3){
                    System.out.println("Qual ação foi executada: ");
                    System.out.println("1-Aumentar numero de Livro no estoque");
                    System.out.println("2-Diminuir numero de Livro no estoque");
                    System.out.println("3-Voltar");
                    
                    opcao = ValidadorM.lerInt(sc,"Escolha uma opcao: ");

                    switch(opcao){
                        case 1 -> {
                            int quantidade = ValidadorM.lerInt(sc,"Quantos exemplares deseja adicionar? ");    
                            livro.adicionarEstoque(quantidade);
                            System.out.println("Alteracao feita com sucesso");
                            return;
                        }
                        case 2 -> {
                            int quantidade = ValidadorM.lerInt(sc, "Quantos exemplares deseja retirar? ");
                            livro.diminuirEstoque(quantidade);
                            System.out.println("Alteracao feita com sucesso");
                            return;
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
        Set<String> generos = new LinkedHashSet<>();
        for(BibliotecaM livro : vetBiblioteca){
            generos.add(livro.getGenero());
        }
        if(generos.isEmpty()){
            System.out.println("Nenhum genero encontrado");
            return;
        }
        System.out.println("Generos disponiveis");
        for (String genero : generos){
                System.out.println("- " + genero);
            }
        String generoescolhido = ValidadorM.lerTextoObrigatorio(sc, "Digite o genero desejado: ");
        boolean encontrado = false;
        System.out.println("Livros encontrado");
        for(BibliotecaM livro : vetBiblioteca){
            if(livro.getGenero().equalsIgnoreCase(generoescolhido)){
                System.out.println("- " + livro.getNomeDoLivro());
                encontrado = true;
            }
            
        }
        if(!encontrado){
                System.out.println("Nenhum livro encontrado desse autor");
            }
    }


    public void listarLivroPorAutor(Scanner sc){
        if(semLivro()){
            return;
        }
        Set<String> autores = new LinkedHashSet<>();
        for(BibliotecaM livro : vetBiblioteca){
            autores.add(livro.getAutor());
        }
        if(autores.isEmpty()){
            System.out.println("Nenhum autor encontrado");
            return;
        }
        System.out.println("Autores disponiveis");
        for (String autor : autores){
            System.out.println("- " + autor);
            }
        String autorescolhido = ValidadorM.lerTextoObrigatorio(sc, "Digite o autor desejado: ");
        boolean encontrado = false;
        System.out.println("Livros encontrado");
        for(BibliotecaM livro : vetBiblioteca){
            if(livro.getAutor().equalsIgnoreCase(autorescolhido)){
                System.out.println("- " + livro.getNomeDoLivro());
                encontrado = true;
            }
        }
        if(!encontrado){
                System.out.println("Nenhum livro encontrado desse autor");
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
            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");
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
        BibliotecaM livro = buscarPorNome(nomelivro);
        if (livro == null){
            System.out.println("Livro nao cadastrado no estoque");
            return;
        }
        String novonome = ValidadorM.lerTextoObrigatorio(sc, "Digite o novo nome do livro: ");
        if(emprestimos.possuiEmprestimoAtivoLivro(livro)){
            System.out.println("Livro esta emprestado no momento e nao pode ter seu nome alterado");
            return;
        }
        BibliotecaM existente = buscarPorNome(novonome);
        if (existente != null && existente != livro){
            System.out.println("Ja existe outro livro com esse nome");
            return;
        }
        livro.setNomeDoLivro(novonome);
        System.out.println("Alteracao feita com sucesso");
    }
    public void alterarAutor(Scanner sc){
        String nomelivro = ValidadorM.lerTextoObrigatorio(sc, "Digite o nome do livro que deseja alterar: ");
        for (BibliotecaM livro : vetBiblioteca){
            if (livro.getNomeDoLivro().equalsIgnoreCase(nomelivro)){
                String novoautor = ValidadorM.lerTextoSemNumero(sc, "Digite o novo nome do autor: ");
                livro.setAutor(novoautor);
                System.out.println("Alteracao feita com sucesso");
                return;
            }
        }
        System.out.println("Livro nao cadastrado no estoque");
    }
    public void alterarGenero(Scanner sc){
        String nomelivro = ValidadorM.lerTextoObrigatorio(sc, "Digite o nome do livro que deseja alterar: ");
        for (BibliotecaM livro : vetBiblioteca){
            if (livro.getNomeDoLivro().equalsIgnoreCase(nomelivro)){
                String novogenero = ValidadorM.lerTextoSemNumero(sc, "Digite o novo nome do genero: ");
                livro.setGenero(novogenero);
                System.out.println("Alteracao feita com sucesso");
                return;
            }
        }
        System.out.println("Livro nao cadastrado no estoque");
    }
    public void alterarTudo(Scanner sc, EmprestimoC emprestimos){
        String nomelivro = ValidadorM.lerTextoObrigatorio(sc, "Digite o nome do livro que deseja alterar: ");
        BibliotecaM livro = buscarPorNome(nomelivro);
        if (livro == null){
            System.out.println("Livro nao cadastrado no estoque");
            return;
        }
        String novonome = ValidadorM.lerTextoObrigatorio(sc, "Digite o novo nome do livro: ");
        BibliotecaM existente = buscarPorNome(novonome);
        if (existente != null && existente != livro){
        System.out.println("Ja existe outro livro com esse nome");
        return;
        }
        if(emprestimos.possuiEmprestimoAtivoLivro(livro)){
            System.out.println("Livro esta emprestado no momento e nao pode ter seu nome alterado");
            return;
        }
        livro.setNomeDoLivro(novonome);
        String novoautor = ValidadorM.lerTextoSemNumero(sc, "Digite o novo nome do autor: ");
        livro.setAutor(novoautor);
        String novogenero = ValidadorM.lerTextoSemNumero(sc, "Digite o novo nome do genero: ");
        livro.setGenero(novogenero);
        System.out.println("Alteracao feita com sucesso");
        } 
}


