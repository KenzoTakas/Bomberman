package br.ufpel.poo.bomberman.modelo;

import br.ufpel.poo.bomberman.entidades.Parede;

/**
 * O labirinto: uma matriz quadrada de células.
 * Usa composição: o tabuleiro "tem" várias Celulas.
 * As paredes de concreto vêm do arquivo de mapa (layout fixo).
 */
public class Tabuleiro {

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
}
