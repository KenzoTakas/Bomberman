package br.ufpel.poo.bomberman.entidades;

/**
 * Power-up que aumenta em 1 a quantidade de bombas simultâneas. Herda de PowerUp.
 */
public class PowerUpBomba extends PowerUp {

    @Override
    public void aplicar(Jogador jogador) {
        jogador.setMaxBombas(jogador.getMaxBombas() + 1);
    }

    @Override
    public char getSimbolo() {
        return 'B';
    }

    @Override
    public String getDescricao() {
        return "+1 bomba ao mesmo tempo";
    }
}
