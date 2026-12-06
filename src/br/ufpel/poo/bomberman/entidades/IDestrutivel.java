package br.ufpel.poo.bomberman.entidades;

/**
 * Interface para tudo que reage ao fogo das bombas: Jogador, Inimigos e Caixote.
 * Uma interface descreve "o que a classe faz" (pode ser destruída), e não
 * "o que ela é". A explosão só precisa saber que o objeto é IDestrutivel;
 * cada classe decide o que acontece com ela (polimorfismo).
 */
public interface IDestrutivel {

    /** O que acontece com o objeto quando o fogo de uma bomba o atinge. */
    void receberExplosao();

    /** Quantos pontos o jogador ganha quando este objeto é atingido. */
    int getPontos();
}
