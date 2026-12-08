package main.java.br.com.bibliotecarelembrar.Controle;
import java.util.ArrayList;
import java.util.Scanner;

import main.java.br.com.bibliotecarelembrar.Modelo.*;

import java.util.List;
import java.util.Collections;

public class EmprestimoC {
    private final ArrayList<EmprestimoM> vetEmprestimo;

    public List<EmprestimoM> getVetEmprestimo(){
        return Collections.unmodifiableList(vetEmprestimo);
    }

    public EmprestimoC() {
        vetEmprestimo = new ArrayList<EmprestimoM>();
    }

    public boolean possuiEmprestimosAtivos(String cpf){
        for(EmprestimoM emprestimo : vetEmprestimo){
            if(emprestimo.isAtivo() && emprestimo.getCliente().getCPF().equals(cpf)){
                return true;
            }
        }
        return false;
    }

    public boolean possuiEmprestimosAtivosEmpregado(String cpf){
        for(EmprestimoM emprestimo : vetEmprestimo){
            if(emprestimo.isAtivo() && emprestimo.getEmpregado().getCPF().equals(cpf)){
                return true;
            }
        }
        return false;
    }

    public boolean possuiEmprestimoAtivoLivro(BibliotecaM livro) {

        for (EmprestimoM emprestimo : vetEmprestimo) {

            if (emprestimo.isAtivo() &&
                emprestimo.getLivro() == livro) {

                return true;
            }
        }

        return false;
    }

    public void registrarEmprestimo(EmprestimoM emprestimo){
        if (emprestimo == null) {
            throw new IllegalArgumentException("Emprestimo nao pode ser nulo");
            }
        vetEmprestimo.add(emprestimo);
    }
}   
