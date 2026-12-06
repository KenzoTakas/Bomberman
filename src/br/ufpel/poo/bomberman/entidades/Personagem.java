package br.ufpel.poo.bomberman.entidades;

/**
 * Classe abstrata com o que todo personagem tem em comum: posição (linha e
 * coluna) e se está vivo. Jogador e Inimigo herdam daqui (herança).
 * É abstrata porque não existe um "personagem genérico" no jogo.
 */
public abstract class Personagem {

    private int linha;
    private int coluna;
    private boolean vivo = true;

    public Personagem(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }

    public int getLinha() {
        return linha;
    }

    public void setLinha(int linha) {
        this.linha = linha;
    }

    public int getColuna() {
        return coluna;
    }

    public void setColuna(int coluna) {
        this.coluna = coluna;
    }

    public boolean isVivo() {
        return vivo;
    }

    public void setVivo(boolean vivo) {
        this.vivo = vivo;
    }

    /** Diz se o personagem está na posição (linha, coluna). */
    public boolean estaEm(int linha, int coluna) {
        return this.linha == linha && this.coluna == coluna;
    }
}
