package br.ufpel.poo.bomberman.entidades;

/**
 * Classe abstrata para os itens especiais escondidos sob os caixotes.
 * Cada tipo de power-up melhora o jogador de um jeito diferente: as classes
 * filhas sobrescrevem aplicar() (herança e polimorfismo).
 */
public abstract class PowerUp {

    /** Melhora um atributo do jogador que pegou o power-up. */
    public abstract void aplicar(Jogador jogador);

    /** Letra que aparece no desenho e no arquivo de save. */
    public abstract char getSimbolo();

    /** Texto mostrado quando o jogador pega o power-up. */
    public abstract String getDescricao();
}
