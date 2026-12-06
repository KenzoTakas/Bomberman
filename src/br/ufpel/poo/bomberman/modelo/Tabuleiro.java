package br.ufpel.poo.bomberman.modelo;

import br.ufpel.poo.bomberman.entidades.Caixote;
import br.ufpel.poo.bomberman.entidades.Parede;
import java.util.ArrayList;
import java.util.Random;

/**
 * O labirinto: uma matriz quadrada de células.
 * Usa composição: o tabuleiro "tem" várias Celulas.
 * As paredes de concreto vêm do arquivo de mapa (layout fixo).
 */
public class Tabuleiro {

    // As 4 direções possíveis: Norte (cima), Sul (baixo), Leste (direita) e Oeste (esquerda).
    // Ex.: andar na direção d = somar DIRECAO_LINHA[d] na linha e DIRECAO_COLUNA[d] na coluna.
    public static final int[] DIRECAO_LINHA = {-1, 1, 0, 0};
    public static final int[] DIRECAO_COLUNA = {0, 0, 1, -1};

    private Celula[][] celulas;
    private int tamanho;
    private int linhaInicial;   // onde o jogador começa (marcado com 'J' no arquivo)
    private int colunaInicial;

    /**
     * Monta o tabuleiro a partir do layout lido do arquivo.
     * '#' = parede, 'J' = início do jogador, '.' = chão livre.
     */
    public Tabuleiro(char[][] layout) {
        tamanho = layout.length;
        celulas = new Celula[tamanho][tamanho];
        for (int l = 0; l < tamanho; l++) {
            for (int c = 0; c < tamanho; c++) {
                celulas[l][c] = new Celula();
                if (layout[l][c] == '#') {
                    celulas[l][c].setBloco(new Parede());
                } else if (layout[l][c] == 'J') {
                    linhaInicial = l;
                    colunaInicial = c;
                }
            }
        }
    }

    public int getTamanho() {
        return tamanho;
    }

    public Celula getCelula(int linha, int coluna) {
        return celulas[linha][coluna];
    }

    public int getLinhaInicial() {
        return linhaInicial;
    }

    public int getColunaInicial() {
        return colunaInicial;
    }

    /** Diz se a posição está dentro da matriz. */
    public boolean dentro(int linha, int coluna) {
        return linha >= 0 && linha < tamanho && coluna >= 0 && coluna < tamanho;
    }

    /** Diz se a posição existe e se dá para entrar nela. */
    public boolean estaLivre(int linha, int coluna) {
        return dentro(linha, coluna) && celulas[linha][coluna].estaLivre();
    }

    /** Tira do mapa os caixotes que foram destruídos por uma explosão. */
    public void removerCaixotesDestruidos() {
        for (int l = 0; l < tamanho; l++) {
            for (int c = 0; c < tamanho; c++) {
                celulas[l][c].removerCaixoteDestruido();
            }
        }
    }

    /** Distância (em passos, sem diagonal) entre uma posição e o início do jogador. */
    public int distanciaDoInicio(int linha, int coluna) {
        return Math.abs(linha - linhaInicial) + Math.abs(coluna - colunaInicial);
    }

    /**
     * Espalha caixotes em posições sorteadas.
     * O Random recebido foi criado com a semente do jogo, então a mesma
     * semente sempre gera os caixotes nos mesmos lugares.
     * As células a até 2 passos do início ficam livres, para o jogador
     * conseguir plantar a primeira bomba e fugir.
     */
    public void sortearCaixotes(Random sorteio, int quantidade) {
        // Lista de todas as células de chão que podem receber um caixote
        ArrayList<Celula> candidatas = new ArrayList<Celula>();
        for (int l = 0; l < tamanho; l++) {
            for (int c = 0; c < tamanho; c++) {
                if (celulas[l][c].getBloco() == null && distanciaDoInicio(l, c) > 2) {
                    candidatas.add(celulas[l][c]);
                }
            }
        }
        // Sorteia uma célula da lista, coloca o caixote e tira ela da lista
        for (int i = 0; i < quantidade && !candidatas.isEmpty(); i++) {
            Celula escolhida = candidatas.remove(sorteio.nextInt(candidatas.size()));
            escolhida.setBloco(new Caixote());
        }
    }
}
