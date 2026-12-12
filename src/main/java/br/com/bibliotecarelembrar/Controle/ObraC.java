
package br.com.bibliotecarelembrar.Controle;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import br.com.bibliotecarelembrar.Modelo.ObraM;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

/**
 * Controla as obras cadastradas no sistema.
 * Uma obra e identificada globalmente pelo ISBN, independentemente
 * da biblioteca que possui exemplares dela.
 */
public class ObraC {

    private final Map<String, ObraM> obrasPorISBN = new LinkedHashMap<>();

    public List<ObraM> getVetObras() {
        return List.copyOf(obrasPorISBN.values());
    }

    public void cadastrarObra(Scanner sc) {

        String isbn;

        try {
            isbn = ValidadorM.formatarISBN(
                ValidadorM.lerTextoObrigatorio(sc, "ISBN: ")
            );
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return;
        }

        if (buscarPorISBN(isbn) != null) {
            System.out.println("ISBN ja cadastrado no sistema");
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

        obrasPorISBN.put(novaObra.getIsbn(), novaObra);

        System.out.println("Obra cadastrada");
    }

    public void listarObras() {

        if (obrasPorISBN.isEmpty()) {
            System.out.println("Sem obras cadastradas no sistema");
            return;
        }

        for (ObraM obra : obrasPorISBN.values()) {
            System.out.println(obra);
        }
    }

    public void buscarObra(Scanner sc) {

        if (obrasPorISBN.isEmpty()) {
            System.out.println("Sem obras cadastradas no sistema");
            return;
        }

        String isbn = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o ISBN da obra que deseja buscar: "
        );

        ObraM obra = buscarPorISBN(isbn);

        if (obra == null) {
            System.out.println("Obra nao encontrada");
            return;
        }

        System.out.println(obra);
    }

    public ObraM buscarPorISBN(String isbn) {

        if (isbn == null || isbn.isBlank()) {
            return null;
        }

        try {
            return obrasPorISBN.get(ValidadorM.formatarISBN(isbn));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Remove a obra globalmente e os exemplares que apontam para ela.
     * O historico dos emprestimos continua guardado em EmprestimoC,
     * pois cada EmprestimoM ainda mantem a referencia ao exemplar.
     */
    public void removerObra(
        Scanner sc,
        EmprestimoC emprestimos,
        ExemplarC exemplares
    ) {

        if (obrasPorISBN.isEmpty()) {
            System.out.println("Sem obras cadastradas no sistema");
            return;
        }

        String isbn = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o ISBN da obra que deseja remover: "
        );

        ObraM obra = buscarPorISBN(isbn);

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

        exemplares.removerExemplaresDaObra(obra);
        obrasPorISBN.remove(obra.getIsbn());

        System.out.println("Obra removida com sucesso");
    }

    public void atualizarDadosObra(Scanner sc, EmprestimoC emprestimos) {

        if (obrasPorISBN.isEmpty()) {
            System.out.println("Sem obras cadastradas no sistema");
            return;
        }

        String isbn = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o ISBN da obra que deseja atualizar: "
        );

        ObraM obra = buscarPorISBN(isbn);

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

                case 1 -> alterarNome(sc, emprestimos, obra);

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

                case 6 -> alterarTudo(sc, emprestimos, obra);
                case 7 -> System.out.println("Voltando...");
                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private void alterarNome(
        Scanner sc,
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

        for (ObraM existente : obrasPorISBN.values()) {
            if (existente != obra &&
                existente.getNomeDoLivro().equalsIgnoreCase(novoNome)) {
                System.out.println("Ja existe outra obra com esse nome no sistema");
                return;
            }
        }

        obra.setNomeDoLivro(novoNome);
        System.out.println("Alteracao feita com sucesso");
    }

    private void alterarTudo(
        Scanner sc,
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

        for (ObraM existente : obrasPorISBN.values()) {
            if (existente != obra &&
                existente.getNomeDoLivro().equalsIgnoreCase(novoNome)) {
                System.out.println("Ja existe outra obra com esse nome no sistema");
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

    public void listarObraPorGenero(Scanner sc) {

        if (obrasPorISBN.isEmpty()) {
            System.out.println("Sem obras cadastradas no sistema");
            return;
        }

        Set<String> generos = new LinkedHashSet<>();
        for (ObraM obra : obrasPorISBN.values()) {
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

        for (ObraM obra : obrasPorISBN.values()) {
            if (obra.getGenero().equalsIgnoreCase(generoEscolhido)) {
                System.out.println("- " + obra.getNomeDoLivro());
                encontrado = true;
            }
        }

        if (!encontrado) {
            System.out.println("Nenhuma obra encontrada desse genero");
        }
    }

    public void listarObraPorAutor(Scanner sc) {

        if (obrasPorISBN.isEmpty()) {
            System.out.println("Sem obras cadastradas no sistema");
            return;
        }

        Set<String> autores = new LinkedHashSet<>();
        for (ObraM obra : obrasPorISBN.values()) {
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

        for (ObraM obra : obrasPorISBN.values()) {
            if (obra.getAutor().equalsIgnoreCase(autorEscolhido)) {
                System.out.println("- " + obra.getNomeDoLivro());
                encontrado = true;
            }
        }

        if (!encontrado) {
            System.out.println("Nenhuma obra encontrada desse autor");
        }
    }

    public void listarObraPor(Scanner sc) {

        if (obrasPorISBN.isEmpty()) {
            System.out.println("Sem obras cadastradas no sistema");
            return;
        }

        int opcao = 0;
        while (opcao != 3) {

            System.out.println("1 - Listar obras por genero");
            System.out.println("2 - Listar obras por autor");
            System.out.println("3 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {
                case 1 -> listarObraPorGenero(sc);
                case 2 -> listarObraPorAutor(sc);
                case 3 -> System.out.println("Voltando...");
                default -> System.out.println("Opcao invalida");
            }
        }
    }
}
