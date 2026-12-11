package br.com.bibliotecarelembrar.Modelo;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EmprestimoM{

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private ClienteM cliente;
    private EmpregadoM empregado;
    private ExemplarM exemplar;
    private LocalDateTime dataEmprestimo;
    private LocalDateTime prazoDevolucao;
    private LocalDateTime dataDevolucao;

    public EmprestimoM(ClienteM cliente, EmpregadoM empregado, ExemplarM exemplar, LocalDateTime dataEmprestimo, LocalDateTime prazoDevolucao, LocalDateTime dataDevolucao){
        if (cliente == null || empregado == null || exemplar == null) {
            throw new IllegalArgumentException(
                "Cliente, empregado e exemplar são obrigatórios"
            );
        }

        if (dataEmprestimo == null || prazoDevolucao == null) {
            throw new IllegalArgumentException("Datas são obrigatórias");
        }

        if (prazoDevolucao.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException(
                "O prazo não pode ser anterior ao empréstimo"
            );
        }
        this.cliente = cliente;
        this.empregado = empregado;
        this.exemplar = exemplar;
        this.dataEmprestimo = dataEmprestimo;
        this.prazoDevolucao = prazoDevolucao;
        this.dataDevolucao = dataDevolucao;
    }

    public ClienteM getCliente(){
        return cliente;
    }

    public EmpregadoM getEmpregado(){
        return empregado;
    }

    public ExemplarM getExemplar(){
        return exemplar;
    }

    public LocalDateTime getDataEmprestimo(){
        return dataEmprestimo;
    }

    public LocalDateTime getPrazoDevolucao(){
        return prazoDevolucao;
    }

    public LocalDateTime getDataDevolucao(){
        return dataDevolucao;
    }
    
    public boolean isAtivo(){
        return dataDevolucao == null;
    }

    public void devolver(){
        if(!isAtivo()){
        throw new IllegalStateException("Este emprestimo ja foi devolvido.");
        }
        dataDevolucao = LocalDateTime.now();
    }
    private LocalDateTime referencia(){
    return isAtivo() ? LocalDateTime.now() : dataDevolucao;
    }

    public boolean estaAtrasado(){
        return referencia().isAfter(prazoDevolucao);
    }

    public long diasDeAtraso(){
        if(!estaAtrasado()){
            return 0;
        }
        long segundos = Duration.between(prazoDevolucao, referencia()).getSeconds();
        return (segundos + 86399)/86400;
    }
    @Override
    public String toString() {
        String situacao =isAtivo() ? "Ainda nao devolvido" : "Devolvido em: " + dataDevolucao.format(FORMATO);
        return "Cliente: " + cliente.getNome() +
                "\nexemplar: " + exemplar.getTombo() +
                "\nEmpregado: " + empregado.getNome() +
                "\nData do empréstimo: " + dataEmprestimo.format(FORMATO) +
                "\nPrazo de devolução: " + prazoDevolucao.format(FORMATO) + 
                "\nSituacao: " + situacao;
    }
}