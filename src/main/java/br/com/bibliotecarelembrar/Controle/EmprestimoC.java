package br.com.bibliotecarelembrar.Controle;

import br.com.bibliotecarelembrar.Modelo.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoC {

    private final List<EmprestimoM> vetEmprestimo =
        new ArrayList<>();

    private static final int PRAZO_DIAS = 14;

    public EmprestimoM registrarEmprestimo(
        ClienteM cliente,
        EmpregadoM empregado,
        ExemplarM exemplar
    ) {

        if (cliente == null || empregado == null || exemplar == null) {
            throw new IllegalArgumentException(
                "Cliente, empregado e exemplar são obrigatórios"
            );
        }

        if (!cliente.isAtivo()) {
            throw new IllegalStateException("Cliente inativo");
        }

        if (!empregado.isAtivo()) {
            throw new IllegalStateException("Empregado inativo");
        }

        if (!exemplar.isDisponivel()) {
            throw new IllegalStateException(
                "Exemplar indisponível"
            );
        }

        LocalDateTime dataEmprestimo = LocalDateTime.now();

        EmprestimoM novoEmprestimo = new EmprestimoM(
            cliente,
            empregado,
            exemplar,
            dataEmprestimo,
            dataEmprestimo.plusDays(PRAZO_DIAS),
            null
        );

        exemplar.emprestar();

        vetEmprestimo.add(novoEmprestimo);

        return novoEmprestimo;
    }

    public EmprestimoM devolverEmprestimo(
        String cpf,
        String tombo
    ) {

        String cpfNormalizado = normalizarCPF(cpf);
        String tomboNormalizado = normalizarTombo(tombo);

        for (EmprestimoM emprestimo : vetEmprestimo) {

            boolean clienteCorrespondente =
                normalizarCPF(emprestimo.getCliente().getCPF())
                    .equals(cpfNormalizado);

            boolean exemplarCorrespondente =
                normalizarTombo(
                    emprestimo.getExemplar().getTombo()
                ).equals(tomboNormalizado);

            if (
                emprestimo.isAtivo() &&
                clienteCorrespondente &&
                exemplarCorrespondente
            ) {

                emprestimo.getExemplar().devolver();

                emprestimo.devolver();

                return emprestimo;
            }
        }

        return null;
    }

    public boolean possuiEmprestimosAtivosCliente(String cpf) {

        String cpfNormalizado = normalizarCPF(cpf);

        return vetEmprestimo.stream()
            .anyMatch(emprestimo ->
                emprestimo.isAtivo() &&
                normalizarCPF(emprestimo.getCliente().getCPF())
                    .equals(cpfNormalizado)
            );
    }

    public boolean possuiEmprestimoAtivoExemplar(
        ExemplarM exemplar
    ) {

        if (exemplar == null) {
            return false;
        }

        return vetEmprestimo.stream()
            .anyMatch(emprestimo ->
                emprestimo.isAtivo() &&
                normalizarTombo(
                    emprestimo.getExemplar().getTombo()
                ).equals(normalizarTombo(exemplar.getTombo()))
            );
    }

    public boolean possuiEmprestimoAtivoObra(ObraM obra) {

        if (obra == null) {
            return false;
        }

        return vetEmprestimo.stream()
            .anyMatch(emprestimo ->
                emprestimo.isAtivo() &&
                emprestimo.getExemplar().getObra().getIsbn()
                    .equalsIgnoreCase(obra.getIsbn())
            );
    }

    public List<EmprestimoM> listarEmprestimosAtivos() {
        return vetEmprestimo.stream()
            .filter(EmprestimoM::isAtivo)
            .toList();
    }

    public List<EmprestimoM> listarHistoricoDeEmprestimos() {
        return List.copyOf(vetEmprestimo);
    }

    public List<EmprestimoM> getVetEmprestimo() {
        return List.copyOf(vetEmprestimo);
    }

    private String normalizarCPF(String cpf) {

        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF inválido");
        }

        return cpf.replaceAll("\\D", "");
    }

    private String normalizarTombo(String tombo) {

        if (tombo == null || tombo.isBlank()) {
            throw new IllegalArgumentException("Tombo inválido");
        }

        return tombo.trim().toUpperCase();
    }
}