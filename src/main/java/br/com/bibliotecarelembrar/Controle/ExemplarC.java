
package br.com.bibliotecarelembrar.Controle;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.ExemplarM;
import br.com.bibliotecarelembrar.Modelo.ObraM;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class ExemplarC {

    private final Map<String, LinkedHashMap<String, ExemplarM>> exemplaresPorBiblioteca =
        new LinkedHashMap<>();

    private String codigoBiblioteca(BibliotecaM biblioteca) {
        if (biblioteca == null) {
            throw new IllegalArgumentException("Biblioteca invalida");
        }
        return biblioteca.getCodigo().trim().toUpperCase();
    }

    private LinkedHashMap<String, ExemplarM> obterExemplares(BibliotecaM biblioteca) {
        return exemplaresPorBiblioteca.computeIfAbsent(
            codigoBiblioteca(biblioteca),
            chave -> new LinkedHashMap<>()
        );
    }

    public List<ExemplarM> getVetExemplares(BibliotecaM biblioteca) {
        if (biblioteca == null) {
            return List.of();
        }

        Map<String, ExemplarM> exemplares = exemplaresPorBiblioteca.get(
            codigoBiblioteca(biblioteca)
        );

        return exemplares == null ? List.of() : List.copyOf(exemplares.values());
    }

    public void cadastrarExemplar(Scanner sc,BibliotecaM biblioteca,ObraC obras
    ) {

        if (biblioteca == null || obras == null) {
            System.out.println("Biblioteca ou cadastro de obras invalido");
            return;
        }

        if (obras.getVetObras().isEmpty()) {
            System.out.println("Sem obras cadastradas no sistema");
            return;
        }

        String isbn = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o ISBN da obra: "
        );

        ObraM obra = obras.buscarPorISBN(isbn);

        if (obra == null) {
            System.out.println("Obra nao encontrada no sistema");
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

        obterExemplares(biblioteca).put(
            normalizarTombo(tombo),
            novoExemplar
        );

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

        Map<String, ExemplarM> exemplares = exemplaresPorBiblioteca.get(
            codigoBiblioteca(biblioteca)
        );

        if (exemplares == null) {
            return null;
        }

        return exemplares.get(normalizarTombo(tombo));
    }

    public List<ExemplarM> listarExemplaresDisponiveis(BibliotecaM biblioteca) {

        List<ExemplarM> disponiveis = new ArrayList<>();

        for (ExemplarM exemplar : getVetExemplares(biblioteca)) {
            if (exemplar.isDisponivel()) {
                disponiveis.add(exemplar);
            }
        }

        return List.copyOf(disponiveis);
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

    /** Usado quando a obra e removida do cadastro global. */
    public void removerExemplaresDaObra(ObraM obra) {

        if (obra == null) {
            return;
        }

        for (Map<String, ExemplarM> exemplares : exemplaresPorBiblioteca.values()) {
            exemplares.values().removeIf(
                exemplar -> exemplar.getObra().getIsbn().equals(obra.getIsbn())
            );
        }
    }

    private boolean semExemplar(BibliotecaM biblioteca) {

        if (biblioteca == null || getVetExemplares(biblioteca).isEmpty()) {
            System.out.println("Sem exemplares cadastrados nesta biblioteca");
            return true;
        }

        return false;
    }

    private String normalizarTombo(String tombo) {
        return tombo.trim().toUpperCase();
    }

    public void salvarDados(){
        List<String> linhas = exemplaresPorBiblioteca.values()
        .stream()
        .flatMap(mapaInterno -> mapaInterno.values().stream())
        .map(ExemplarM::toCSV)
        .toList();

        Utilidades.salvarLinhas("Exemplar.txt", linhas);
    }

    public void carregarDados(ObraC obras, BibliotecaC bibliotecas) {
        exemplaresPorBiblioteca.clear();

        for (String linha : Utilidades.lerLinhas("Exemplar.txt")) {
            String[] dados = linha.split(";", -1);
            if (dados.length != 6) {
                throw new IllegalArgumentException("Linha de exemplar invalida");
            }

            String isbn = dados[1];
            String codigo = dados[2];

            ObraM obra = obras.buscarPorISBN(isbn);
            BibliotecaM biblioteca = bibliotecas.buscarBibliotecaPorCodigo(codigo);

            if (obra == null || biblioteca == null) {
                throw new IllegalStateException(
                    "Nao foi possivel localizar a obra ou biblioteca do exemplar " + dados[0]
                );
            }

            ExemplarM exemplar = ExemplarM.fromCSV(linha, obra, biblioteca);
            obterExemplares(biblioteca).put(
                normalizarTombo(exemplar.getTombo()),
                exemplar
            );
        }
    }
}
