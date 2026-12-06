package br.ufpel.poo.bomberman.entidades;

/**
 * Bloco destrutível (caixote de madeira). Herda de Bloco.
 * Pode esconder um power-up ou a porta de saída (guardados na Celula).
 */
public class Caixote extends Bloco {

    @Override
    public char getSimbolo() {
        return 'C';
    }
}
