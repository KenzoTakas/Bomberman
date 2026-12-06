package br.ufpel.poo.bomberman.arquivos;

/**
 * Uma linha do ranking: nome do jogador e pontuação.
 * Atributos privados com getters (encapsulamento).
 */
public class RegistroRanking {

    private String nome;
    private int pontos;

    public RegistroRanking(String nome, int pontos) {
        this.nome = nome;
        this.pontos = pontos;
    }

    public String getNome() {
        return nome;
    }

    public int getPontos() {
        return pontos;
    }
}
