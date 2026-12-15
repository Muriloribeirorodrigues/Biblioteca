
package br.com.bibliotecarelembrar.Controle;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import br.com.bibliotecarelembrar.Modelo.EmpregadoM;
import br.com.bibliotecarelembrar.Modelo.Pessoa;
import br.com.bibliotecarelembrar.Modelo.ValidadorM;

public class EmpregadoC {

    private final Map<String, EmpregadoM> empregados = new LinkedHashMap<>();

    public void cadastrarEmpregado(Scanner sc) {

        String cpf = ValidadorM.lerCPF(sc, "CPF: ");

        EmpregadoM existente = empregados.get(cpf);

        if (existente != null) {
            if (existente.isAtivo()) {
                System.out.println("Cpf ja cadastrado");
                return;
            }

            System.out.println("Ja existe um cadastro inativo com esse cpf");

            String resposta = ValidadorM.lerTextoObrigatorio(
                sc, "Deseja reativar esse cadastro? (S/N)"
            );

            if (resposta.equalsIgnoreCase("S")) {
                existente.ativar();
                System.out.println("Empregado reativado com sucesso");
            } else if (resposta.equalsIgnoreCase("N")) {
                System.out.println("Operacao cancelada");
            } else {
                throw new IllegalArgumentException("Opcao invalida");
            }

            return;
        }

        String nome = ValidadorM.lerTextoSemNumero(sc, "Nome: ");
        String telefone = ValidadorM.lerTelefone(sc, "Telefone: ");
        LocalDate nascimento = ValidadorM.lerData(sc, "Data de nascimento: ");
        String cargo = ValidadorM.lerTextoSemNumero(sc, "Cargo: ");
        char sexo = ValidadorM.lerSexo(
            sc, "Digite M (Masculino) ou F (Feminino): "
        );

        EmpregadoM novoEmpregado = new EmpregadoM(
            nome, telefone, cpf, nascimento, cargo, sexo
        );

        empregados.put(novoEmpregado.getCPF(), novoEmpregado);

        System.out.println("Empregado cadastrado");
    }

    public void listarEmpregado() {

        if (semEmpregado()) {
            return;
        }

        List<EmpregadoM> ativos = empregados.values()
            .stream()
            .filter(EmpregadoM::isAtivo)
            .toList();

        Pessoa.listarPessoas(ativos);
    }

    public void buscarEmpregado(Scanner sc) {

        if (semEmpregado()) {
            return;
        }

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o cpf do empregado que deseja buscar: "
        );

        EmpregadoM encontrado = buscarEmpregadoPorCPF(cpf);

        if (encontrado == null) {
            System.out.println("Empregado nao encontrado");
            return;
        }

        System.out.println(encontrado);
    }

    public EmpregadoM buscarEmpregadoPorCPF(String cpf) {

        if (cpf == null) {
            return null;
        }

        EmpregadoM empregado = empregados.get(cpf);

        if (empregado != null && empregado.isAtivo()) {
            return empregado;
        }

        return null;
    }

    public EmpregadoM buscarCadastroPorCPF(String cpf) {
        if (cpf == null) {
            return null;
        }
        return empregados.get(cpf);
    }

    public void removeEmpregado(Scanner sc, EmprestimoC emprestimos) {

        if (semEmpregado()) {
            return;
        }

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o cpf do empregado que deseja remover: "
        );

        EmpregadoM empregado = buscarEmpregadoPorCPF(cpf);

        if (empregado == null) {
            System.out.println("Empregado nao encontrado");
            return;
        }

        if (emprestimos.possuiEmprestimosAtivosEmpregado(cpf)) {
            System.out.println(
                "Empregado possui um emprestimo ativo e nao pode ser removido"
            );
            return;
        }

        empregado.desativar();

        System.out.println("Empregado removido com sucesso!");
    }

    public void atualizarDadosEmpregado(Scanner sc) {

        if (semEmpregado()) {
            return;
        }

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o CPF do empregado que deseja atualizar: "
        );

        EmpregadoM empregado = buscarEmpregadoPorCPF(cpf);

        if (empregado == null) {
            System.out.println("Empregado nao encontrado");
            return;
        }

        int opcao = 0;

        while (opcao != 7) {

            System.out.println("1 - Atualizar nome do empregado");
            System.out.println("2 - Atualizar telefone do empregado");
            System.out.println("3 - Atualizar data de nascimento do empregado");
            System.out.println("4 - Atualizar sexo do empregado");
            System.out.println("5 - Atualizar cargo do empregado");
            System.out.println("6 - Alterar tudo");
            System.out.println("7 - Voltar");

            opcao = ValidadorM.lerInt(sc, "Escolha uma opcao: ");

            switch (opcao) {
                case 1 -> {
                    empregado.setNome(
                        ValidadorM.lerTextoSemNumero(
                            sc, "Digite o novo nome do empregado: "
                        )
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 2 -> {
                    empregado.setTelefone(
                        ValidadorM.lerTelefone(
                            sc, "Digite o novo telefone do empregado: "
                        )
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 3 -> {
                    empregado.setNascimento(
                        ValidadorM.lerData(
                            sc, "Digite a nova data de nascimento do empregado: "
                        )
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 4 -> {
                    empregado.setSexo(
                        ValidadorM.lerSexo(
                            sc, "Digite o novo sexo do empregado: "
                        )
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 5 -> {
                    empregado.setCargo(
                        ValidadorM.lerTextoObrigatorio(
                            sc, "Digite o novo cargo do empregado: "
                        )
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 6 -> {
                    empregado.setNome(
                        ValidadorM.lerTextoSemNumero(
                            sc, "Digite o novo nome do empregado: "
                        )
                    );
                    empregado.setTelefone(
                        ValidadorM.lerTelefone(
                            sc, "Digite o novo telefone do empregado: "
                        )
                    );
                    empregado.setNascimento(
                        ValidadorM.lerData(
                            sc, "Digite a nova data de nascimento do empregado: "
                        )
                    );
                    empregado.setSexo(
                        ValidadorM.lerSexo(
                            sc, "Digite o novo sexo do empregado: "
                        )
                    );
                    empregado.setCargo(
                        ValidadorM.lerTextoObrigatorio(
                            sc, "Digite o novo cargo do empregado: "
                        )
                    );
                    System.out.println("Alteracao feita com sucesso");
                }

                case 7 -> System.out.println("Voltar");

                default -> System.out.println("Opcao invalida");
            }
        }
    }

    private boolean semEmpregado() {

        for (EmpregadoM empregado : empregados.values()) {
            if (empregado.isAtivo()) {
                return false;
            }
        }

        System.out.println("Sem empregados cadastrados");
        return true;
    }

    public void reativarCadastro(Scanner sc) {

        boolean encontrou = false;

        for (EmpregadoM empregado : empregados.values()) {
            if (!empregado.isAtivo()) {
                System.out.println(empregado);
                encontrou = true;
            }
        }

        if (!encontrou) {
            System.out.println("Nao existem empregados inativos");
            return;
        }

        String cpf = ValidadorM.lerCPF(
            sc, "Digite o cpf que deseja reativar: "
        );

        EmpregadoM empregado = empregados.get(cpf);

        if (empregado == null) {
            System.out.println("Nao existe esse CPF no sistema");
            return;
        }

        if (empregado.isAtivo()) {
            System.out.println("Empregado ja esta ativo");
            return;
        }

        empregado.ativar();

        System.out.println("Cadastro reativado com sucesso");
    }

    public void salvarDados(){
        List<String> linhas = empregados.values()
            .stream()
            .map(EmpregadoM::toCSV)
            .toList();

        Utilidades.salvarLinhas("Empregado.txt", linhas);
    }

    public void carregarDados() {
        empregados.clear();

        for (String linha : Utilidades.lerLinhas("Empregado.txt")) {
            EmpregadoM empregado = EmpregadoM.fromCSV(linha);
            empregados.put(empregado.getCPF(), empregado);
        }
    }
}
