package br.com.bibliotecarelembrar.Controle;

import br.com.bibliotecarelembrar.Modelo.ObraM;
import br.com.bibliotecarelembrar.Modelo.ExemplarM;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CatalogoC {

    private final Map<String, ObraM> obrasPorIsbn = new HashMap<>();

    private final Map<String, ExemplarM> exemplaresPorTombo =
        new HashMap<>();

    public void cadastrarObra(ObraM obra) {

        if (obra == null) {
            throw new IllegalArgumentException("Obra inválida");
        }

        String isbn = normalizarISBN(obra.getIsbn());

        if (obrasPorIsbn.containsKey(isbn)) {
            throw new IllegalArgumentException("ISBN já cadastrado");
        }

        obrasPorIsbn.put(isbn, obra);
    }

    public ObraM buscarObraPorISBN(String isbn) {
        return obrasPorIsbn.get(normalizarISBN(isbn));
    }

    public List<ObraM> listarObras() {
        return List.copyOf(obrasPorIsbn.values());
    }

    public boolean removerObra(String isbn) {

        String chave = normalizarISBN(isbn);

        ObraM obra = obrasPorIsbn.get(chave);

        if (obra == null) {
            return false;
        }

        boolean possuiExemplares = exemplaresPorTombo.values()
            .stream()
            .anyMatch(exemplar ->
                normalizarISBN(exemplar.getObra().getIsbn())
                    .equals(chave)
            );

        if (possuiExemplares) {
            return false;
        }

        obrasPorIsbn.remove(chave);
        return true;
    }

    // CADASTRO DE EXEMPLARES

    public ExemplarM cadastrarExemplar(
        String isbn,
        String tombo,
        String localizacao
    ) {

        ObraM obra = buscarObraPorISBN(isbn);

        if (obra == null) {
            throw new IllegalArgumentException("Obra não encontrada");
        }

        String chaveTombo = normalizarTombo(tombo);

        if (exemplaresPorTombo.containsKey(chaveTombo)) {
            throw new IllegalArgumentException("Tombo já cadastrado");
        }

        ExemplarM exemplar = new ExemplarM(
            tombo,
            localizacao,
            obra
        );

        exemplaresPorTombo.put(chaveTombo, exemplar);

        return exemplar;
    }

    public ExemplarM buscarExemplarPorTombo(String tombo) {
        return exemplaresPorTombo.get(normalizarTombo(tombo));
    }

    public List<ExemplarM> listarExemplares() {
        return List.copyOf(exemplaresPorTombo.values());
    }

    public List<ExemplarM> listarExemplaresDisponiveis() {
        return exemplaresPorTombo.values()
            .stream()
            .filter(ExemplarM::isDisponivel)
            .toList();
    }

    public long contarExemplaresDisponiveis(String isbn) {

        ObraM obra = buscarObraPorISBN(isbn);

        if (obra == null) {
            return 0;
        }

        return exemplaresPorTombo.values()
            .stream()
            .filter(ExemplarM::isDisponivel)
            .filter(exemplar -> exemplar.getObra() == obra)
            .count();
    }

    public boolean retirarExemplarDeCirculacao(String tombo) {

        ExemplarM exemplar = buscarExemplarPorTombo(tombo);

        if (exemplar == null || !exemplar.isAtivo()) {
            return false;
        }

        exemplar.retirarDeCirculacao();

        return true;
    }

    private String normalizarISBN(String isbn) {

        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN inválido");
        }

        return isbn.replaceAll("[\\s-]", "").toUpperCase();
    }

    private String normalizarTombo(String tombo) {

        if (tombo == null || tombo.isBlank()) {
            throw new IllegalArgumentException("Tombo inválido");
        }

        return tombo.trim().toUpperCase();
    }
}