package br.com.bibliotecarelembrar.Controle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.ExemplarM;
import br.com.bibliotecarelembrar.Modelo.ObraM;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class CatalogoC {

    private final Map<String, ArrayList<ObraM>> vetObras = new HashMap<>();

    private final Map<String, ArrayList<ExemplarM>> vetExemplares = new HashMap<>();

    private String codigoBiblioteca(BibliotecaM biblioteca) {

        if (biblioteca == null) {
            throw new IllegalArgumentException("Biblioteca invalida");
        }

        return biblioteca.getCodigo().trim().toUpperCase();
    }

    private ArrayList<ObraM> obterObras(BibliotecaM biblioteca) {

        return vetObras.computeIfAbsent(
            codigoBiblioteca(biblioteca),
            chave -> new ArrayList<>()
        );
    }

    private ArrayList<ExemplarM> obterExemplares(BibliotecaM biblioteca) {

        return vetExemplares.computeIfAbsent(
            codigoBiblioteca(biblioteca),
            chave -> new ArrayList<>()
        );
    }

    public List<ObraM> getVetObras(BibliotecaM biblioteca) {

        if (biblioteca == null) {
            return List.of();
        }

        return List.copyOf(
            vetObras.getOrDefault(
                codigoBiblioteca(biblioteca),
                new ArrayList<>()
            )
        );
    }

    public List<ExemplarM> getVetExemplares(BibliotecaM biblioteca) {

        if (biblioteca == null) {
            return List.of();
        }

        return List.copyOf(
            vetExemplares.getOrDefault(
                codigoBiblioteca(biblioteca),
                new ArrayList<>()
            )
        );
    }

    // OBRAS

    public void cadastrarObra(Scanner sc, BibliotecaM biblioteca) {

        ArrayList<ObraM> obras = obterObras(biblioteca);

        String isbn = ValidadorM.lerTextoObrigatorio(sc, "ISBN: ");

        if (buscarPorISBN(isbn, biblioteca) != null) {
            System.out.println("ISBN ja cadastrado nesta biblioteca");
            return;
        }

        String nome = ValidadorM.lerTextoObrigatorio(sc, "Nome do livro: ");
        String autor = ValidadorM.lerTextoSemNumero(sc, "Autor: ");
        String editora = ValidadorM.lerTextoObrigatorio(sc, "Editora: ");
        String genero = ValidadorM.lerTextoSemNumero(sc, "Genero: ");
        int ano = ValidadorM.lerInt(sc, "Ano de publicacao: ");

        ObraM novaObra = new ObraM(
            isbn,
            nome,
            autor,
            editora,
            genero,
            ano
        );

        obras.add(novaObra);

        System.out.println("Obra cadastrada");
    }

    public void listarObras(BibliotecaM biblioteca) {

        List<ObraM> obras = getVetObras(biblioteca);

        if (obras.isEmpty()) {
            System.out.println("Sem obras cadastradas nesta biblioteca");
            return;
        }

        for (ObraM obra : obras) {
            System.out.println(obra);
        }
    }

    public void buscarObra(Scanner sc, BibliotecaM biblioteca) {

        if (semObra(biblioteca)) {
            return;
        }

        String isbn = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o ISBN da obra que deseja buscar: "
        );

        ObraM obra = buscarPorISBN(isbn, biblioteca);

        if (obra == null) {
            System.out.println("Obra nao encontrada");
            return;
        }

        System.out.println(obra);
    }

    public ObraM buscarPorISBN(String isbn, BibliotecaM biblioteca) {

        if (isbn == null || biblioteca == null) {
            return null;
        }

        String isbnProcurado = normalizarISBN(isbn);

        for (ObraM obra : getVetObras(biblioteca)) {

            if (normalizarISBN(obra.getIsbn()).equals(isbnProcurado)) {
                return obra;
            }
        }

        return null;
    }

    public void removerObra(
        Scanner sc,
        BibliotecaM biblioteca,
        EmprestimoC emprestimos
    ) {

        if (semObra(biblioteca)) {
            return;
        }

        String isbn = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o ISBN da obra que deseja remover: "
        );

        ObraM obra = buscarPorISBN(isbn, biblioteca);

        if (obra == null) {
            System.out.println("Obra nao encontrada");
            return;
        }

        if (emprestimos.possuiEmprestimoAtivoObra(obra)) {
            System.out.println(
                "Obra possui emprestimo em andamento e nao pode ser removida"
            );
            return;
        }

        obterObras(biblioteca).remove(obra);

        obterExemplares(biblioteca).removeIf(
            exemplar -> exemplar.getObra() == obra
        );

        System.out.println("Obra removida com sucesso");
    }

    public void atualizarDadosObra(
        Scanner sc,
        BibliotecaM biblioteca,
        EmprestimoC emprestimos
    ) {

        if (semObra(biblioteca)) {
            return;
        }

        String isbn = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o ISBN da obra que deseja atualizar: "
        );

        ObraM obra = buscarPorISBN(isbn, biblioteca);

        if (obra == null) {
            System.out.println("Obra nao encontrada");
            return;
        }

        int opcao = 0;

        while (opcao != 7) {

            System.out.println("1 - Alterar nome do livro");
            System.out.println("2 - Alterar autor");
            System.out.println("3 - Alterar editora");
            System.out.println("4 - Alterar genero");
            System.out.println("5 - Alterar ano de publicacao");
            System.out.println("6 - Alterar tudo");
            System.out.println("7 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {

                case 1 -> alterarNome(
                    sc, biblioteca, emprestimos, obra
                );

                case 2 -> {
                    if (emprestimos.possuiEmprestimoAtivoObra(obra)) {
                        System.out.println(
                            "Obra possui emprestimo ativo e nao pode ser alterada"
                        );
                        break;
                    }

                    obra.setAutor(
                        ValidadorM.lerTextoSemNumero(sc, "Digite o novo autor: ")
                    );

                    System.out.println("Alteracao feita com sucesso");
                }

                case 3 -> {
                    if (emprestimos.possuiEmprestimoAtivoObra(obra)) {
                        System.out.println(
                            "Obra possui emprestimo ativo e nao pode ser alterada"
                        );
                        break;
                    }

                    obra.setEditora(
                        ValidadorM.lerTextoObrigatorio(sc, "Digite a nova editora: ")
                    );

                    System.out.println("Alteracao feita com sucesso");
                }

                case 4 -> {
                    if (emprestimos.possuiEmprestimoAtivoObra(obra)) {
                        System.out.println(
                            "Obra possui emprestimo ativo e nao pode ser alterada"
                        );
                        break;
                    }

                    obra.setGenero(
                        ValidadorM.lerTextoSemNumero(sc, "Digite o novo genero: ")
                    );

                    System.out.println("Alteracao feita com sucesso");
                }

                case 5 -> {
                    if (emprestimos.possuiEmprestimoAtivoObra(obra)) {
                        System.out.println(
                            "Obra possui emprestimo ativo e nao pode ser alterada"
                        );
                        break;
                    }

                    obra.setAnoPublicacao(
                        ValidadorM.lerInt(sc, "Digite o novo ano de publicacao: ")
                    );

                    System.out.println("Alteracao feita com sucesso");
                }

                case 6 -> alterarTudo(
                    sc, biblioteca, emprestimos, obra
                );

                case 7 -> System.out.println("Voltando...");

                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private void alterarNome(
        Scanner sc,
        BibliotecaM biblioteca,
        EmprestimoC emprestimos,
        ObraM obra
    ) {

        String novoNome = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o novo nome do livro: "
        );

        if (emprestimos.possuiEmprestimoAtivoObra(obra)) {
            System.out.println(
                "Livro esta emprestado no momento e nao pode ter seu nome alterado"
            );
            return;
        }

        for (ObraM existente : getVetObras(biblioteca)) {

            if (existente != obra &&
                existente.getNomeDoLivro().equalsIgnoreCase(novoNome)) {

                System.out.println(
                    "Ja existe outro livro com esse nome nesta biblioteca"
                );
                return;
            }
        }

        obra.setNomeDoLivro(novoNome);

        System.out.println("Alteracao feita com sucesso");
    }

    private void alterarTudo(
        Scanner sc,
        BibliotecaM biblioteca,
        EmprestimoC emprestimos,
        ObraM obra
    ) {

        if (emprestimos.possuiEmprestimoAtivoObra(obra)) {
            System.out.println(
                "Livro esta emprestado no momento e nao pode ter seus dados alterados"
            );
            return;
        }

        String novoNome = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o novo nome do livro: "
        );

        for (ObraM existente : getVetObras(biblioteca)) {

            if (existente != obra &&
                existente.getNomeDoLivro().equalsIgnoreCase(novoNome)) {

                System.out.println(
                    "Ja existe outro livro com esse nome nesta biblioteca"
                );
                return;
            }
        }

        String novoAutor = ValidadorM.lerTextoSemNumero(
            sc, "Digite o novo autor: "
        );

        String novaEditora = ValidadorM.lerTextoObrigatorio(
            sc, "Digite a nova editora: "
        );

        String novoGenero = ValidadorM.lerTextoSemNumero(
            sc, "Digite o novo genero: "
        );

        int novoAno = ValidadorM.lerInt(
            sc, "Digite o novo ano de publicacao: "
        );

        obra.setNomeDoLivro(novoNome);
        obra.setAutor(novoAutor);
        obra.setEditora(novaEditora);
        obra.setGenero(novoGenero);
        obra.setAnoPublicacao(novoAno);

        System.out.println("Alteracao feita com sucesso");
    }

    public void listarObraPorGenero(Scanner sc, BibliotecaM biblioteca) {

        if (semObra(biblioteca)) {
            return;
        }

        Set<String> generos = new LinkedHashSet<>();

        for (ObraM obra : getVetObras(biblioteca)) {
            generos.add(obra.getGenero());
        }

        System.out.println("Generos disponiveis");

        for (String genero : generos) {
            System.out.println("- " + genero);
        }

        String generoEscolhido = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o genero desejado: "
        );

        boolean encontrado = false;

        System.out.println("Obras encontradas");

        for (ObraM obra : getVetObras(biblioteca)) {

            if (obra.getGenero().equalsIgnoreCase(generoEscolhido)) {
                System.out.println("- " + obra.getNomeDoLivro());
                encontrado = true;
            }
        }

        if (!encontrado) {
            System.out.println("Nenhuma obra encontrada desse genero");
        }
    }

    public void listarObraPorAutor(Scanner sc, BibliotecaM biblioteca) {

        if (semObra(biblioteca)) {
            return;
        }

        Set<String> autores = new LinkedHashSet<>();

        for (ObraM obra : getVetObras(biblioteca)) {
            autores.add(obra.getAutor());
        }

        System.out.println("Autores disponiveis");

        for (String autor : autores) {
            System.out.println("- " + autor);
        }

        String autorEscolhido = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o autor desejado: "
        );

        boolean encontrado = false;

        System.out.println("Obras encontradas");

        for (ObraM obra : getVetObras(biblioteca)) {

            if (obra.getAutor().equalsIgnoreCase(autorEscolhido)) {
                System.out.println("- " + obra.getNomeDoLivro());
                encontrado = true;
            }
        }

        if (!encontrado) {
            System.out.println("Nenhuma obra encontrada desse autor");
        }
    }

    public void listarObraPor(Scanner sc, BibliotecaM biblioteca) {

        if (semObra(biblioteca)) {
            return;
        }

        int opcao = 0;

        while (opcao != 3) {

            System.out.println("1 - Listar obras por genero");
            System.out.println("2 - Listar obras por autor");
            System.out.println("3 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {
                case 1 -> listarObraPorGenero(sc, biblioteca);
                case 2 -> listarObraPorAutor(sc, biblioteca);
                case 3 -> System.out.println("Voltando...");
                default -> System.out.println("Opcao invalida");
            }
        }
    }

    // EXEMPLARES

    public void cadastrarExemplar(Scanner sc, BibliotecaM biblioteca) {

        if (semObra(biblioteca)) {
            return;
        }

        String isbn = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o ISBN da obra: "
        );

        ObraM obra = buscarPorISBN(isbn, biblioteca);

        if (obra == null) {
            System.out.println("Obra nao encontrada nesta biblioteca");
            return;
        }

        String tombo = ValidadorM.lerTextoObrigatorio(
            sc, "Tombo do exemplar: "
        );

        if (buscarExemplarPorTombo(tombo, biblioteca) != null) {
            System.out.println("Tombo ja cadastrado nesta biblioteca");
            return;
        }

        String localizacao = ValidadorM.lerTextoObrigatorio(
            sc, "Localizacao do exemplar: "
        );

        ExemplarM novoExemplar = new ExemplarM(
            tombo, localizacao, obra, biblioteca
        );

        obterExemplares(biblioteca).add(novoExemplar);

        System.out.println("Exemplar cadastrado");
    }

    public void listarExemplares(BibliotecaM biblioteca) {

        List<ExemplarM> exemplares = getVetExemplares(biblioteca);

        if (exemplares.isEmpty()) {
            System.out.println("Sem exemplares cadastrados nesta biblioteca");
            return;
        }

        for (ExemplarM exemplar : exemplares) {
            System.out.println(exemplar);
        }
    }

    public void buscarExemplar(Scanner sc, BibliotecaM biblioteca) {

        if (semExemplar(biblioteca)) {
            return;
        }

        String tombo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o tombo do exemplar: "
        );

        ExemplarM exemplar = buscarExemplarPorTombo(tombo, biblioteca);

        if (exemplar == null) {
            System.out.println("Exemplar nao encontrado");
            return;
        }

        System.out.println(exemplar);
    }

    public ExemplarM buscarExemplarPorTombo(
        String tombo,
        BibliotecaM biblioteca
    ) {

        if (tombo == null || biblioteca == null) {
            return null;
        }

        for (ExemplarM exemplar : getVetExemplares(biblioteca)) {

            if (exemplar.getTombo().equalsIgnoreCase(tombo.trim())) {
                return exemplar;
            }
        }

        return null;
    }

    public List<ExemplarM> listarExemplaresDisponiveis(BibliotecaM biblioteca) {

        ArrayList<ExemplarM> disponiveis = new ArrayList<>();

        for (ExemplarM exemplar : getVetExemplares(biblioteca)) {

            if (exemplar.isDisponivel()) {
                disponiveis.add(exemplar);
            }
        }

        return Collections.unmodifiableList(disponiveis);
    }

    public void atualizarLocalizacaoExemplar(Scanner sc, BibliotecaM biblioteca) {

        if (semExemplar(biblioteca)) {
            return;
        }

        String tombo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o tombo do exemplar: "
        );

        ExemplarM exemplar = buscarExemplarPorTombo(tombo, biblioteca);

        if (exemplar == null || !exemplar.isAtivo()) {
            System.out.println("Exemplar nao encontrado ou fora de circulacao");
            return;
        }

        exemplar.setLocalizacao(
            ValidadorM.lerTextoObrigatorio(sc, "Digite a nova localizacao: ")
        );

        System.out.println("Alteracao feita com sucesso");
    }

    public void retirarExemplar(
        Scanner sc,
        BibliotecaM biblioteca,
        EmprestimoC emprestimos
    ) {

        if (semExemplar(biblioteca)) {
            return;
        }

        String tombo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o tombo do exemplar que deseja retirar: "
        );

        ExemplarM exemplar = buscarExemplarPorTombo(tombo, biblioteca);

        if (exemplar == null || !exemplar.isAtivo()) {
            System.out.println(
                "Exemplar nao encontrado ou ja retirado de circulacao"
            );
            return;
        }

        if (emprestimos.possuiEmprestimoAtivoExemplar(exemplar)) {
            System.out.println(
                "Exemplar possui emprestimo em andamento e nao pode ser retirado"
            );
            return;
        }

        exemplar.retirarDeCirculacao();

        System.out.println("Exemplar retirado de circulacao");
    }

    private boolean semObra(BibliotecaM biblioteca) {

        if (biblioteca == null || getVetObras(biblioteca).isEmpty()) {
            System.out.println("Sem obras cadastradas nesta biblioteca");
            return true;
        }

        return false;
    }

    private boolean semExemplar(BibliotecaM biblioteca) {

        if (biblioteca == null || getVetExemplares(biblioteca).isEmpty()) {
            System.out.println("Sem exemplares cadastrados nesta biblioteca");
            return true;
        }

        return false;
    }

    private String normalizarISBN(String isbn) {
        return isbn.replaceAll("[\\s-]", "").toUpperCase();
    }
}