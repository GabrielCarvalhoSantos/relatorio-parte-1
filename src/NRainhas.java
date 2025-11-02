import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Classe que implementa o algoritmo Hill-Climbing para resolver o problema das N-Rainhas
 *
 * Representação do tabuleiro:
 * - Vetor pos[0..n-1] onde o índice representa a coluna e o valor representa a linha da rainha
 * - Exemplo: pos[2] = 5 significa que há uma rainha na coluna 2, linha 5
 */

public class NRainhas {

    private int[] posicoes;  // Posição de cada rainha (índice = coluna, valor = linha)
    private int n;           // Tamanho do tabuleiro
    private Random random;
    private int passos;
    private int reiniciosRealizados;

    // Parâmetros do algoritmo
    private static final int MAX_MOVIMENTOS_LATERAIS = 100;
    private static final int MAX_REINÍCIOS = 1000;

    /**
     * Construtor que inicializa o tabuleiro com n rainhas
     * @param n Tamanho do tabuleiro (n x n)
     */
    public NRainhas(int n) {
        this.n = n;
        this.posicoes = new int[n];
        this.random = new Random();
        this.passos = 0;
        this.reiniciosRealizados = 0;
    }

    /**
     * Inicializa o tabuleiro com posições aleatórias para as rainhas
     * Cada coluna terá uma rainha em uma linha aleatória
     */
    public void inicializarAleatorio() {
        for (int i = 0; i < n; i++) {
            posicoes[i] = random.nextInt(n);
        }
        passos = 0;
    }

    /**
     * Calcula o número de conflitos (pares de rainhas que se atacam)
     * Função heurística: quanto menor, melhor
     *
     * @return Número total de conflitos no tabuleiro atual
     */
    public int calcularConflitos() {
        int conflitos = 0;

        // Para cada par de rainhas, verifica se há conflito
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                // Verifica se estão na mesma linha
                if (posicoes[i] == posicoes[j]) {
                    conflitos++;
                }
                // Verifica se estão na mesma diagonal
                // Diagonal: diferença absoluta entre linhas = diferença absoluta entre colunas
                if (Math.abs(posicoes[i] - posicoes[j]) == Math.abs(i - j)) {
                    conflitos++;
                }
            }
        }

        return conflitos;
    }

    /**
     * Calcula o número de conflitos se movermos a rainha da coluna col para a linha novaLinha
     * Otimização: calcula apenas os conflitos que envolvem essa rainha específica
     *
     * @param col Coluna da rainha a ser movida
     * @param novaLinha Nova linha para a rainha
     * @return Número de conflitos com a nova configuração
     */
    public int calcularConflitosParcial(int col, int novaLinha) {
        int linhaOriginal = posicoes[col];
        posicoes[col] = novaLinha;
        int conflitos = calcularConflitos();
        posicoes[col] = linhaOriginal;
        return conflitos;
    }

    /**
     * Representa um movimento possível no tabuleiro
     */
    private class Movimento {
        int coluna;
        int linha;
        int conflitos;

        Movimento(int coluna, int linha, int conflitos) {
            this.coluna = coluna;
            this.linha = linha;
            this.conflitos = conflitos;
        }
    }

    /**
     * Gera todos os vizinhos possíveis movendo cada rainha para outras linhas
     * @return Lista de movimentos possíveis com suas respectivas heurísticas
     */
    public List<Movimento> gerarVizinhos() {
        List<Movimento> vizinhos = new ArrayList<>();

        // Para cada coluna (cada rainha)
        for (int col = 0; col < n; col++) {
            // Para cada linha possível (exceto a atual)
            for (int linha = 0; linha < n; linha++) {
                if (linha != posicoes[col]) {
                    int conflitos = calcularConflitosParcial(col, linha);
                    vizinhos.add(new Movimento(col, linha, conflitos));
                }
            }
        }

        return vizinhos;
    }

    /**
     * Implementa o algoritmo Hill-Climbing com reinícios aleatórios
     * @return true se encontrou uma solução, false caso contrário
     */
    public boolean hillClimbing() {
        reiniciosRealizados = 0;

        while (reiniciosRealizados < MAX_REINÍCIOS) {
            if (reiniciosRealizados > 0) {
                inicializarAleatorio();
            }

            int movimentosLaterais = 0;
            int conflitoAtual = calcularConflitos();

            // Loop principal do Hill-Climbing
            while (true) {
                // Condição de parada: solução encontrada
                if (conflitoAtual == 0) {
                    return true;
                }

                // Gera todos os vizinhos
                List<Movimento> vizinhos = gerarVizinhos();

                // Encontra o melhor movimento
                int melhorConflito = Integer.MAX_VALUE;
                List<Movimento> melhoresMovimentos = new ArrayList<>();

                for (Movimento mov : vizinhos) {
                    if (mov.conflitos < melhorConflito) {
                        melhorConflito = mov.conflitos;
                        melhoresMovimentos.clear();
                        melhoresMovimentos.add(mov);
                    } else if (mov.conflitos == melhorConflito) {
                        melhoresMovimentos.add(mov);
                    }
                }

                // Se não há melhora, verifica movimentos laterais ou reinicia
                if (melhorConflito >= conflitoAtual) {
                    if (melhorConflito == conflitoAtual && movimentosLaterais < MAX_MOVIMENTOS_LATERAIS) {
                        // Permite movimento lateral
                        movimentosLaterais++;
                    } else {
                        // Preso em ótimo local, precisa reiniciar
                        reiniciosRealizados++;
                        break;
                    }
                } else {
                    movimentosLaterais = 0;
                }

                // Escolhe aleatoriamente entre os melhores movimentos (desempate)
                Movimento escolhido = melhoresMovimentos.get(random.nextInt(melhoresMovimentos.size()));
                posicoes[escolhido.coluna] = escolhido.linha;
                conflitoAtual = escolhido.conflitos;
                passos++;
            }
        }

        return false; // Não encontrou solução após MAX_REINÍCIOS tentativas
    }

    /**
     * Retorna uma cópia do estado atual do tabuleiro
     */
    public int[] getEstado() {
        return posicoes.clone();
    }

    /**
     * Retorna o número de passos realizados
     */
    public int getPassos() {
        return passos;
    }

    /**
     * Retorna o número de reinícios realizados
     */
    public int getReiniciosRealizados() {
        return reiniciosRealizados;
    }

    /**
     * Imprime o tabuleiro de forma visual
     */
    public void imprimirTabuleiro() {
        System.out.println("\nTabuleiro " + n + "x" + n + ":");

        // Para tabuleiros grandes, imprime apenas as posições
        if (n > 20) {
            System.out.print("Posições das rainhas: [");
            for (int i = 0; i < n; i++) {
                System.out.print(posicoes[i]);
                if (i < n - 1) System.out.print(", ");
            }
            System.out.println("]");
            return;
        }

        // Para tabuleiros menores, imprime visualmente
        for (int linha = 0; linha < n; linha++) {
            for (int col = 0; col < n; col++) {
                if (posicoes[col] == linha) {
                    System.out.print("Q ");
                } else {
                    System.out.print(". ");
                }
            }
            System.out.println();
        }
    }

    /**
     * Retorna uma string representando as posições das rainhas
     */
    public String getPosicoes() {
        return Arrays.toString(posicoes);
    }
}
