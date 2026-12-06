package br.ufpel.poo.bomberman.entidades;

import br.ufpel.poo.bomberman.modelo.Jogo;

/**
 * Inimigo comum: lento e anda de forma totalmente aleatória.
 * Herda de Inimigo e sobrescreve mover() (polimorfismo).
 */
public class InimigoComum extends Inimigo {

    public InimigoComum(Jogo jogo, int linha, int coluna) {
        super(jogo, linha, coluna, 800); // um passo a cada 0,8 s
    }

    @Override
    public void mover() {
        moverAleatorio();
    }

    @Override
    public String getTipo() {
        return "COMUM";
    }
}
