package br.ufpel.poo.bomberman.entidades;

/**
 * Classe abstrata para os blocos que ocupam uma célula do labirinto.
 * Não existe um "bloco genérico": só Parede e Caixote, que herdam desta classe.
 * Cada filho sobrescreve getSimbolo() (polimorfismo).
 */
public abstract class Bloco {

    /** Caractere que representa o bloco no arquivo de save. */
    public abstract char getSimbolo();
}
