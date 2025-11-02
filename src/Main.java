import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final int NUM_EXECUCOES = 30; // Número de execuções por valor de n
    private static final int[] VALORES_N = {8, 20, 50, 100}; // Valores de n para testar

    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("  ALGORITMO HILL-CLIMBING PARA O PROBLEMA DAS N-RAINHAS");
        System.out.println("═══════════════════════════════════════════════════════════\n");

        // Lista para armazenar as estatísticas de cada valor de n
        List<Estatisticas> todasEstatisticas = new ArrayList<>();

        // Executa os testes para cada valor de n
        for (int n : VALORES_N) {
            System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
            System.out.println("║  TESTANDO COM N = " + n + " RAINHAS");
            System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

            Estatisticas stats = executarTestes(n, NUM_EXECUCOES);
            todasEstatisticas.add(stats);

            System.out.println("\n" + stats);
        }

        // Imprime o relatório final consolidado
        imprimirRelatorioFinal(todasEstatisticas);
    }

    /**
     * Executa múltiplos testes para um dado valor de n
     * @param n Tamanho do tabuleiro
     * @param numExecucoes Número de execuções a realizar
     * @return Estatísticas consolidadas das execuções
     */
    private static Estatisticas executarTestes(int n, int numExecucoes) {
        Estatisticas stats = new Estatisticas(n, numExecucoes);
        NRainhas nRainhas = new NRainhas(n);

        // Primeira execução detalhada para documentação
        System.out.println("─────────────────────────────────────────────────────────────");
        System.out.println("  EXECUÇÃO DETALHADA (Exemplo para documentação)");
        System.out.println("─────────────────────────────────────────────────────────────\n");

        nRainhas.inicializarAleatorio();
        int conflitoInicial = nRainhas.calcularConflitos();

        System.out.println("Estado inicial:");
        System.out.println("  Posições: " + nRainhas.getPosicoes());
        System.out.println("  Conflitos iniciais: " + conflitoInicial);
        nRainhas.imprimirTabuleiro();

        long inicio = System.currentTimeMillis();
        boolean sucesso = nRainhas.hillClimbing();
        long tempo = System.currentTimeMillis() - inicio;

        int conflitoFinal = nRainhas.calcularConflitos();

        System.out.println("\nEstado final:");
        System.out.println("  Posições: " + nRainhas.getPosicoes());
        System.out.println("  Conflitos finais: " + conflitoFinal);
        System.out.println("  Sucesso: " + (sucesso ? "SIM ✓" : "NÃO ✗"));
        System.out.println("  Passos realizados: " + nRainhas.getPassos());
        System.out.println("  Reinícios realizados: " + nRainhas.getReiniciosRealizados());
        System.out.println("  Tempo de execução: " + tempo + " ms");

        if (sucesso && n <= 20) {
            nRainhas.imprimirTabuleiro();
        }

        stats.adicionarExecucao(tempo, nRainhas.getPassos(), nRainhas.getReiniciosRealizados(), sucesso);

        // Execuções restantes (sem impressão detalhada)
        System.out.println("\n─────────────────────────────────────────────────────────────");
        System.out.println("  EXECUTANDO " + (numExecucoes - 1) + " TESTES ADICIONAIS...");
        System.out.println("─────────────────────────────────────────────────────────────");

        int sucessosAdicionais = 0;
        for (int i = 1; i < numExecucoes; i++) {
            nRainhas = new NRainhas(n);
            nRainhas.inicializarAleatorio();

            inicio = System.currentTimeMillis();
            sucesso = nRainhas.hillClimbing();
            tempo = System.currentTimeMillis() - inicio;

            stats.adicionarExecucao(tempo, nRainhas.getPassos(), nRainhas.getReiniciosRealizados(), sucesso);

            if (sucesso) {
                sucessosAdicionais++;
            }

            // Imprime progresso
            if ((i + 1) % 10 == 0 || i == numExecucoes - 1) {
                System.out.printf("  Progresso: %d/%d execuções concluídas\n", i + 1, numExecucoes);
            }
        }

        System.out.println("\n  ✓ Testes concluídos! Sucessos adicionais: " + sucessosAdicionais + "/" + (numExecucoes - 1));

        return stats;
    }

    /**
     * Imprime o relatório final consolidado com todas as estatísticas
     */
    private static void imprimirRelatorioFinal(List<Estatisticas> estatisticas) {
        System.out.println("\n\n");
        System.out.println("╔═══════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                        RELATÓRIO FINAL - RESULTADOS CONSOLIDADOS                  ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════════════════════════╝\n");

        System.out.println("┌─────┬──────────────┬──────────────┬──────────────┬──────────┬─────────────────┐");
        System.out.println("│  n  │ Tempo médio  │ Passos médios│  Reinícios   │  Sucesso │  Observações    │");
        System.out.println("│     │     (ms)     │              │    médios    │    (%)   │                 │");
        System.out.println("├─────┼──────────────┼──────────────┼──────────────┼──────────┼─────────────────┤");

        for (Estatisticas stat : estatisticas) {
            String observacao = "";

            if (stat.getTaxaSucesso() == 100.0) {
                observacao = "Excelente!";
            } else if (stat.getTaxaSucesso() >= 80.0) {
                observacao = "Muito bom";
            } else if (stat.getTaxaSucesso() >= 50.0) {
                observacao = "Razoável";
            } else {
                observacao = "Difícil";
            }

            System.out.printf("│ %3d │   %8.2f   │   %8.2f   │   %8.2f   │  %6.1f  │  %-13s │%n",
                    stat.getN(),
                    stat.getTempoMedio(),
                    stat.getPassosMedio(),
                    stat.getReiniciosMedio(),
                    stat.getTaxaSucesso(),
                    observacao
            );
        }

        System.out.println("└─────┴──────────────┴──────────────┴──────────────┴──────────┴─────────────────┘");

        System.out.println("\n\n═══════════════════════════════════════════════════════════════════════════════════");
        System.out.println("  ANÁLISE DOS RESULTADOS");
        System.out.println("═══════════════════════════════════════════════════════════════════════════════════\n");

        for (Estatisticas stat : estatisticas) {
            System.out.println("▸ N = " + stat.getN() + ":");
            System.out.printf("  • Taxa de sucesso: %.1f%% (%d soluções encontradas em %d tentativas)%n",
                    stat.getTaxaSucesso(), stat.getSucessos(), stat.getNumExecucoes());
            System.out.printf("  • Tempo médio: %.2f ms%n", stat.getTempoMedio());
            System.out.printf("  • Passos médios: %.2f%n", stat.getPassosMedio());
            System.out.printf("  • Reinícios médios: %.2f%n", stat.getReiniciosMedio());

            if (stat.getTaxaSucesso() == 100.0) {
                System.out.println("  → O algoritmo sempre encontrou solução para este tamanho!");
            } else if (stat.getTaxaSucesso() >= 80.0) {
                System.out.println("  → Bom desempenho, com alta taxa de sucesso.");
            } else if (stat.getTaxaSucesso() >= 50.0) {
                System.out.println("  → Desempenho moderado, o problema apresenta mais ótimos locais.");
            } else {
                System.out.println("  → Problema desafiador, muitos ótimos locais encontrados.");
            }
            System.out.println();
        }

        System.out.println("═══════════════════════════════════════════════════════════════════════════════════");
        System.out.println("  CONCLUSÕES");
        System.out.println("═══════════════════════════════════════════════════════════════════════════════════\n");

        System.out.println("1. EFICÁCIA DO ALGORITMO:");
        System.out.println("   O Hill-Climbing com reinícios aleatórios demonstrou ser eficaz para resolver");
        System.out.println("   o problema das N-Rainhas, especialmente para valores menores de N.\n");

        System.out.println("2. ESCALABILIDADE:");
        System.out.println("   Conforme N aumenta, o número de reinícios necessários tende a crescer,");
        System.out.println("   indicando um aumento na complexidade do espaço de busca.\n");

        System.out.println("3. LIMITAÇÕES:");
        System.out.println("   O algoritmo pode ficar preso em ótimos locais, necessitando de reinícios");
        System.out.println("   aleatórios. Para valores muito grandes de N, outras estratégias podem");
        System.out.println("   ser mais apropriadas (ex: algoritmos genéticos, simulated annealing).\n");

        System.out.println("4. OTIMIZAÇÕES IMPLEMENTADAS:");
        System.out.println("   • Movimentos laterais limitados para escapar de platôs");
        System.out.println("   • Reinícios aleatórios quando preso em ótimos locais");
        System.out.println("   • Seleção aleatória entre movimentos equivalentes (desempate)\n");

        System.out.println("═══════════════════════════════════════════════════════════════════════════════════\n");
    }
}
