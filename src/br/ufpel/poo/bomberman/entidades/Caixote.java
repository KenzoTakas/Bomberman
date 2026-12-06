package br.ufpel.poo.bomberman.entidades;

/**
 * Bloco destrutível (caixote de madeira). Herda de Bloco e implementa
 * IDestrutivel, porque o fogo das bombas consegue destruí-lo.
 * Pode esconder um power-up ou a porta de saída (guardados na Celula).
 */
public class Caixote extends Bloco implements IDestrutivel {

    private boolean destruido = false;

    @Override
    public char getSimbolo() {
        return 'C';
    }

    /** O fogo destrói o caixote (o Tabuleiro depois o remove da célula). */
    @Override
    public void receberExplosao() {
        destruido = true;
    }

    @Override
    public int getPontos() {
        return 10;
    }

    public boolean isDestruido() {
        return destruido;
    }
}
