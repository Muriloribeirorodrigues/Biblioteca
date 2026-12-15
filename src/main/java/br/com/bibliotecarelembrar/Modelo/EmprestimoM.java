
package br.com.bibliotecarelembrar.Modelo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EmprestimoM {

    private static final DateTimeFormatter FORMATO =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ClienteM cliente;
    private final EmpregadoM empregado;
    private final ExemplarM exemplar;

    private final LocalDateTime dataEmprestimo;
    private final LocalDateTime prazoDevolucao;

    private LocalDateTime dataDevolucao;

    public EmprestimoM(ClienteM cliente, EmpregadoM empregado, ExemplarM exemplar, LocalDateTime dataEmprestimo, LocalDateTime prazoDevolucao, LocalDateTime dataDevolucao) {

        if (cliente == null || empregado == null || exemplar == null) {
            throw new IllegalArgumentException(
                "Cliente, empregado e exemplar sao obrigatorios"
            );
        }

        if (dataEmprestimo == null || prazoDevolucao == null) {
            throw new IllegalArgumentException("As datas do emprestimo sao obrigatorias");
        }

        if (prazoDevolucao.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("Prazo de devolucao anterior ao emprestimo");
        }

        if (dataDevolucao != null && dataDevolucao.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException("Data de devolucao anterior ao emprestimo");
        }

        this.cliente = cliente;
        this.empregado = empregado;
        this.exemplar = exemplar;
        this.dataEmprestimo = dataEmprestimo;
        this.prazoDevolucao = prazoDevolucao;
        this.dataDevolucao = dataDevolucao;
    }

    public ClienteM getCliente() {
        return cliente;
    }

    public EmpregadoM getEmpregado() {
        return empregado;
    }

    public ExemplarM getExemplar() {
        return exemplar;
    }

    public LocalDateTime getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDateTime getPrazoDevolucao() {
        return prazoDevolucao;
    }

    public LocalDateTime getDataDevolucao() {
        return dataDevolucao;
    }

    public boolean isAtivo() {
        return dataDevolucao == null;
    }

    public void devolver() {
        if (!isAtivo()) {
            throw new IllegalStateException("Este emprestimo ja foi devolvido");
        }

        dataDevolucao = LocalDateTime.now();
    }

    private LocalDateTime referencia() {
        return isAtivo() ? LocalDateTime.now() : dataDevolucao;
    }

    public boolean estaAtrasado() {
        return referencia().isAfter(prazoDevolucao);
    }

    public long diasDeAtraso() {
        if (!estaAtrasado()) {
            return 0;
        }

        long segundos = Duration.between(prazoDevolucao, referencia()).getSeconds();

        return (segundos + 86399) / 86400;
    }

    @Override
    public String toString() {

        String situacao = isAtivo()
            ? "Ainda nao devolvido"
            : "Devolvido em: " + dataDevolucao.format(FORMATO);

        return "Cliente: " + cliente.getNome() +
            "\nLivro: " + exemplar.getObra().getNomeDoLivro() +
            "\nTombo: " + exemplar.getTombo() +
            "\nBiblioteca: " + exemplar.getBiblioteca().getNome() +
            "\nEmpregado: " + empregado.getNome() +
            "\nData do emprestimo: " + dataEmprestimo.format(FORMATO) +
            "\nPrazo de devolucao: " + prazoDevolucao.format(FORMATO) +
            "\nSituacao: " + situacao;
    }

    public String toCSV() {
        String devolucaoStr = dataDevolucao == null
            ? "null"
            : dataDevolucao.format(FORMATO);

        return cliente.getCPF() + ";" +
            empregado.getCPF() + ";" +
            exemplar.getBiblioteca().getCodigo() + ";" +
            exemplar.getTombo() + ";" +
            dataEmprestimo.format(FORMATO) + ";" +
            prazoDevolucao.format(FORMATO) + ";" +
            devolucaoStr;
    }

    public static EmprestimoM fromCSV(
        String linha,
        ClienteM cliente,
        EmpregadoM empregado,
        ExemplarM exemplar
    ) {
        String[] dados = linha.split(";", -1);
        if (dados.length != 7) {
            throw new IllegalArgumentException("Linha de emprestimo invalida");
        }

        LocalDateTime dataEmprestimo = LocalDateTime.parse(dados[4], FORMATO);
        LocalDateTime prazoDevolucao = LocalDateTime.parse(dados[5], FORMATO);
        LocalDateTime dataDevolucao = dados[6].equals("null")
            ? null
            : LocalDateTime.parse(dados[6], FORMATO);

        return new EmprestimoM(
            cliente,
            empregado,
            exemplar,
            dataEmprestimo,
            prazoDevolucao,
            dataDevolucao
        );
    }
}
