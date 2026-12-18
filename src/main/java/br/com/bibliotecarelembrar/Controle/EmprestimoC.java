
package br.com.bibliotecarelembrar.Controle;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

import br.com.bibliotecarelembrar.Modelo.BibliotecaM;
import br.com.bibliotecarelembrar.Modelo.ClienteM;
import br.com.bibliotecarelembrar.Modelo.EmpregadoM;
import br.com.bibliotecarelembrar.Modelo.EmprestimoM;
import br.com.bibliotecarelembrar.Modelo.ExemplarM;
import br.com.bibliotecarelembrar.Modelo.ObraM;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class EmprestimoC {

    private final ArrayList<EmprestimoM> vetEmprestimo;

    public EmprestimoC() {
        vetEmprestimo = new ArrayList<>();
    }

    public List<EmprestimoM> getVetEmprestimo() {
        return Collections.unmodifiableList(vetEmprestimo);
    }

    public void registrarEmprestimo(EmprestimoM emprestimo) {
        if (emprestimo == null) {
            throw new IllegalArgumentException("Emprestimo nao pode ser nulo");
        }
        vetEmprestimo.add(emprestimo);
    }

    public EmprestimoM emprestar(EmpregadoM empregado,ClienteM cliente,ExemplarM exemplar
    ) {

        if (empregado == null || cliente == null || exemplar == null) {
            throw new IllegalArgumentException(
                "Empregado, cliente e exemplar sao obrigatorios"
            );
        }

        if (!empregado.isAtivo()) {
            throw new IllegalStateException("Empregado inativo nao pode realizar emprestimos");
        }

        if (!cliente.isAtivo()) {
            throw new IllegalStateException("Cliente inativo nao pode realizar emprestimos");
        }

        if (!exemplar.isAtivo()) {
            throw new IllegalStateException("Exemplar fora de circulacao");
        }

        if (!exemplar.isDisponivel()) {
            throw new IllegalStateException("Exemplar nao esta disponivel");
        }

        LocalDateTime agora = LocalDateTime.now();
        EmprestimoM novoEmprestimo = new EmprestimoM(cliente,empregado,exemplar,agora,agora.plusDays(14),null
        );

        exemplar.emprestarExemplar();
        registrarEmprestimo(novoEmprestimo);

        return novoEmprestimo;
    }

    public EmprestimoM devolver(ClienteM cliente, ExemplarM exemplar) {

        if (cliente == null || exemplar == null) {
            throw new IllegalArgumentException("Cliente e exemplar sao obrigatorios");
        }

        for (EmprestimoM emprestimo : vetEmprestimo) {
            if (
                emprestimo.isAtivo() &&
                emprestimo.getCliente().getCPF().equals(cliente.getCPF()) &&
                emprestimo.getExemplar() == exemplar
            ) {
                emprestimo.devolver();
                exemplar.devolverExemplar();
                return emprestimo;
            }
        }

        return null;
    }

    public void emprestarLivro(BibliotecaC bibliotecas,ExemplarC exemplares,EmpregadoC empregados,ClienteC clientes,Scanner sc
    ) {

        if (bibliotecas == null || exemplares == null ||
            empregados == null || clientes == null) {
            System.out.println("Erro ao acessar os cadastros");
            return;
        }

        String cpfEmpregado = ValidadorM.lerCPF(
            sc, "Digite o CPF do empregado: "
        );

        EmpregadoM empregadoSelecionado =
            empregados.buscarEmpregadoPorCPF(cpfEmpregado);

        if (empregadoSelecionado == null) {
            System.out.println("Empregado nao encontrado ou inativo");
            return;
        }

        String codigo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o codigo da biblioteca: "
        );

        BibliotecaM biblioteca = bibliotecas.buscarBibliotecaPorCodigo(codigo);

        if (biblioteca == null) {
            System.out.println("Biblioteca nao encontrada");
            return;
        }

        List<ExemplarM> disponiveis =
            exemplares.listarExemplaresDisponiveis(biblioteca);

        if (disponiveis.isEmpty()) {
            System.out.println("Sem exemplares disponiveis nesta biblioteca");
            return;
        }

        System.out.println("Exemplares disponiveis para emprestimo:");
        for (ExemplarM exemplar : disponiveis) {
            System.out.println(exemplar);
        }

        String tombo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o tombo do exemplar que deseja emprestar: "
        );

        ExemplarM exemplarSelecionado =
            exemplares.buscarExemplarPorTombo(tombo, biblioteca);

        if (exemplarSelecionado == null) {
            System.out.println("Exemplar nao encontrado nesta biblioteca");
            return;
        }

        String cpfCliente = ValidadorM.lerCPF(
            sc, "Digite o CPF do cliente: "
        );

        ClienteM clienteSelecionado = clientes.buscarPorCPF(cpfCliente);

        if (clienteSelecionado == null) {
            System.out.println("Cliente nao encontrado ou inativo");
            return;
        }

        try {
            emprestar(empregadoSelecionado, clienteSelecionado, exemplarSelecionado);
            System.out.println("Emprestimo realizado com sucesso!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    /** Interface de console: localiza os dados e chama a regra devolver(). */
    public void devolverLivro(
        BibliotecaC bibliotecas,
        ExemplarC exemplares,
        ClienteC clientes,
        Scanner sc
    ) {

        if (semEmprestimosAtivos()) {
            return;
        }

        if (bibliotecas == null || exemplares == null || clientes == null) {
            System.out.println("Erro ao acessar os cadastros");
            return;
        }

        String codigo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o codigo da biblioteca: "
        );

        BibliotecaM biblioteca = bibliotecas.buscarBibliotecaPorCodigo(codigo);
        if (biblioteca == null) {
            System.out.println("Biblioteca nao encontrada");
            return;
        }

        String cpf = ValidadorM.lerCPF(sc, "Digite o CPF do cliente: ");
        ClienteM cliente = clientes.buscarPorCPF(cpf);
        if (cliente == null) {
            System.out.println("Cliente nao encontrado ou inativo");
            return;
        }

        String tombo = ValidadorM.lerTextoObrigatorio(
            sc, "Digite o tombo do exemplar: "
        );

        ExemplarM exemplar = exemplares.buscarExemplarPorTombo(tombo, biblioteca);
        if (exemplar == null) {
            System.out.println("Exemplar nao encontrado nesta biblioteca");
            return;
        }

        EmprestimoM emprestimo = devolver(cliente, exemplar);
        if (emprestimo == null) {
            System.out.println("Emprestimo nao encontrado para esse cliente");
            return;
        }

        if (emprestimo.estaAtrasado()) {
            System.out.println(
                "Livro devolvido com atraso de " +
                emprestimo.diasDeAtraso() + " dias"
            );
        } else {
            System.out.println("Livro devolvido dentro do prazo");
        }

        System.out.println("Livro devolvido com sucesso");
    }

    public boolean possuiEmprestimosAtivos(String cpf) {
        for (EmprestimoM emprestimo : vetEmprestimo) {
            if (emprestimo.isAtivo() &&
                emprestimo.getCliente().getCPF().equals(cpf)) {
                return true;
            }
        }
        return false;
    }

    public boolean possuiEmprestimosAtivosEmpregado(String cpf) {
        for (EmprestimoM emprestimo : vetEmprestimo) {
            if (emprestimo.isAtivo() &&
                emprestimo.getEmpregado().getCPF().equals(cpf)) {
                return true;
            }
        }
        return false;
    }

    public boolean possuiEmprestimoAtivoObra(ObraM obra) {
        if (obra == null) {
            return false;
        }

        for (EmprestimoM emprestimo : vetEmprestimo) {
            if (emprestimo.isAtivo() &&
                emprestimo.getExemplar().getObra().getIsbn().equals(obra.getIsbn())) {
                return true;
            }
        }
        return false;
    }

        public boolean possuiHistoricoDaObra(ObraM obra) {
        if (obra == null) {
            return false;
        }

        for (EmprestimoM emprestimo : vetEmprestimo) {
            if (emprestimo.getExemplar().getObra().getIsbn().equals(obra.getIsbn())) {
                return true;
            }
        }

        return false;
    }

    public boolean possuiEmprestimoAtivoExemplar(ExemplarM exemplar) {
        if (exemplar == null) {
            return false;
        }

        for (EmprestimoM emprestimo : vetEmprestimo) {
            if (emprestimo.isAtivo() && emprestimo.getExemplar() == exemplar) {
                return true;
            }
        }
        return false;
    }

    public void listarEmprestimosAtivos() {
        if (semEmprestimos()) {
            return;
        }

        int encontrados = 0;
        for (EmprestimoM emprestimo : vetEmprestimo) {
            if (emprestimo.isAtivo()) {
                System.out.println(emprestimo);
                encontrados++;
            }
        }

        if (encontrados == 0) {
            System.out.println("Sem emprestimos ativos");
        }
    }

    public void historicoDeEmprestimos() {
        if (semEmprestimos()) {
            return;
        }

        for (EmprestimoM emprestimo : vetEmprestimo) {
            System.out.println(emprestimo);
        }
    }

    public void listarEmprestimos(Scanner sc) {
        if (semEmprestimos()) {
            return;
        }

        int opcao = 0;
        while (opcao != 3) {
            System.out.println("1 - Listar emprestimos ativos");
            System.out.println("2 - Mostrar historico de emprestimos");
            System.out.println("3 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");
            switch (opcao) {
                case 1 -> listarEmprestimosAtivos();
                case 2 -> historicoDeEmprestimos();
                case 3 -> System.out.println("Voltando...");
                default -> System.out.println("Opcao invalida");
            }
        }
    }

    public void consultarEmprestimosAtivosPorCPF(Scanner sc) {
        if (semEmprestimos()) {
            return;
        }

        String cpf = ValidadorM.lerCPF(sc, "Digite o CPF que deseja consultar: ");
        int encontrados = 0;

        for (EmprestimoM emprestimo : vetEmprestimo) {
            if (emprestimo.getCliente().getCPF().equals(cpf) && emprestimo.isAtivo()) {
                System.out.println(emprestimo);
                encontrados++;
            }
        }

        if (encontrados == 0) {
            System.out.println("Nao existe emprestimo ativo para o CPF informado");
        }
    }

    public void consultarHistoricoDeEmprestimoPorCPF(Scanner sc) {
        if (semEmprestimos()) {
            return;
        }

        String cpf = ValidadorM.lerCPF(sc, "Digite o CPF que deseja consultar: ");
        int encontrados = 0;

        for (EmprestimoM emprestimo : vetEmprestimo) {
            if (emprestimo.getCliente().getCPF().equals(cpf)) {
                System.out.println(emprestimo);
                encontrados++;
            }
        }

        if (encontrados == 0) {
            System.out.println("Nao existe emprestimo para o CPF informado");
        }
    }

    public void consultarEmprestimoPorCPF(Scanner sc) {
        if (semEmprestimos()) {
            return;
        }

        int opcao = 0;
        while (opcao != 3) {
            System.out.println("1 - Listar emprestimos ativos de um CPF");
            System.out.println("2 - Listar historico de emprestimos de um CPF");
            System.out.println("3 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");
            switch (opcao) {
                case 1 -> consultarEmprestimosAtivosPorCPF(sc);
                case 2 -> consultarHistoricoDeEmprestimoPorCPF(sc);
                case 3 -> System.out.println("Voltando...");
                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private boolean semEmprestimos() {
        if (vetEmprestimo.isEmpty()) {
            System.out.println("Sem emprestimos realizados");
            return true;
        }
        return false;
    }

    private boolean semEmprestimosAtivos() {
        for (EmprestimoM emprestimo : vetEmprestimo) {
            if (emprestimo.isAtivo()) {
                return false;
            }
        }

        System.out.println("Nao ha emprestimos pendentes");
        return true;
    }

    public void salvarDados(){
        List<String> linhas = vetEmprestimo.stream()
        .map(EmprestimoM::toCSV)
        .toList();

        Utilidades.salvarLinhas("Emprestimos.txt", linhas);
    }

    public void carregarDados(
        ClienteC clientes,
        EmpregadoC empregados,
        BibliotecaC bibliotecas,
        ExemplarC exemplares){
        
        vetEmprestimo.clear();
        for(String linhas : Utilidades.lerLinhas("Emprestimos.txt")){
            String[] dados = linhas.split(";");

            String cpf_c = dados[0];
            String cpf_e = dados[1];
            String codigo = dados[2];
            String tombo = dados[3];

            ClienteM cliente = clientes.buscarCadastroPorCPF(cpf_c);
            EmpregadoM empregado = empregados.buscarCadastroPorCPF(cpf_e);
            BibliotecaM biblioteca = bibliotecas.buscarBibliotecaPorCodigo(codigo);
            ExemplarM exemplar = exemplares.buscarExemplarPorTombo(tombo, biblioteca);
            if (cliente != null && empregado != null && exemplar != null) {
                EmprestimoM emp = EmprestimoM.fromCSV(linhas, cliente, empregado, exemplar);
                vetEmprestimo.add(emp);
            }
        }
    }
}
