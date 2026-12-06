package br.ufpel.poo.bomberman.entidades;

/**
 * Bloco indestrutível (parede de concreto). Herda de Bloco.
 * Não implementa IDestrutivel, porque o fogo não consegue destruí-la.
 */
public class Parede extends Bloco {

    @Override
    public char getSimbolo() {
        return '#';
    }
}
