public class Estatisticas {

    private int n;
    private int numExecucoes;
    private long tempoTotal;
    private int passosTotal;
    private int reiniciosTotal;
    private int sucessos;

    public Estatisticas(int n, int numExecucoes) {
        this.n = n;
        this.numExecucoes = numExecucoes;
        this.tempoTotal = 0;
        this.passosTotal = 0;
        this.reiniciosTotal = 0;
        this.sucessos = 0;
    }

    public void adicionarExecucao(long tempo, int passos, int reinícios, boolean sucesso) {
        this.tempoTotal += tempo;
        this.passosTotal += passos;
        this.reiniciosTotal += reinícios;
        if (sucesso) {
            this.sucessos++;
        }
    }

    public double getTempoMedio() {
        return (double) tempoTotal / numExecucoes;
    }

    public double getPassosMedio() {
        return (double) passosTotal / numExecucoes;
    }

    public double getReiniciosMedio() {
        return (double) reiniciosTotal / numExecucoes;
    }

    public double getTaxaSucesso() {
        return (double) sucessos * 100 / numExecucoes;
    }

    public int getNumExecucoes() {
        return numExecucoes;
    }

    public int getN() {
        return n;
    }

    public int getSucessos() {
        return sucessos;
    }

    @Override
    public String toString() {
        return String.format(
                "n=%d | Tempo médio: %.2f ms | Passos médios: %.2f | Reinícios médios: %.2f | Sucesso: %.1f%% (%d/%d)",
                n, getTempoMedio(), getPassosMedio(), getReiniciosMedio(),
                getTaxaSucesso(), sucessos, numExecucoes
        );
    }
}
