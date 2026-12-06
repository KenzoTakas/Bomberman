package br.ufpel.poo.bomberman.entidades;

/**
 * Power-up que aumenta em 1 o raio da explosão. Herda de PowerUp.
 */
public class PowerUpRaio extends PowerUp {

    @Override
    public void aplicar(Jogador jogador) {
        jogador.setRaio(jogador.getRaio() + 1);
    }

    @Override
    public char getSimbolo() {
        return 'R';
    }

    @Override
    public String getDescricao() {
        return "+1 no raio da explosão";
    }
}
