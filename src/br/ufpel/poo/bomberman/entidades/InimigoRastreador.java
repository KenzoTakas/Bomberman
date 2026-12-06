package br.ufpel.poo.bomberman.entidades;

import br.ufpel.poo.bomberman.modelo.Jogo;
import br.ufpel.poo.bomberman.modelo.Tabuleiro;

/**
 * Inimigo rastreador: mais rápido que o comum. Se enxergar o jogador na
 * mesma linha ou coluna (sem obstáculo no meio), persegue em linha reta.
 * Herda de Inimigo e sobrescreve mover() (polimorfismo).
 */
public class InimigoRastreador extends Inimigo {

    public InimigoRastreador(Jogo jogo, int linha, int coluna) {
        super(jogo, linha, coluna, 400); // um passo a cada 0,4 s (o dobro da velocidade do comum)
    }

    /**
     * Perseguição: se o caminho até o jogador estiver livre, dá um passo na
     * direção dele (para cima/baixo ou esquerda/direita). Senão, anda aleatoriamente.
     */
    @Override
    public void mover() {
        Jogador jogador = getJogo().getJogador();
        Tabuleiro tabuleiro = getJogo().getTabuleiro();
        if (tabuleiro.caminhoLivre(getLinha(), getColuna(), jogador.getLinha(), jogador.getColuna())) {
            tentarMover(direcao(getLinha(), jogador.getLinha()), direcao(getColuna(), jogador.getColuna()));
        } else {
            moverAleatorio();
        }
    }

    /** Devolve 1, -1 ou 0: para que lado andar para ir de "origem" até "destino". */
    private int direcao(int origem, int destino) {
        if (destino > origem) {
            return 1;
        } else if (destino < origem) {
            return -1;
        }
        return 0;
    }

    @Override
    public String getTipo() {
        return "RASTREADOR";
    }
}
