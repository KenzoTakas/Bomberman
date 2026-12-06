package br.ufpel.poo.bomberman.entidades;

import br.ufpel.poo.bomberman.modelo.Bomba;
import br.ufpel.poo.bomberman.modelo.Jogo;
import br.ufpel.poo.bomberman.modelo.Tabuleiro;

/**
 * Inimigo sabotador: desarma bombas do jogador e as transforma em armadilhas.
 * Herda de Inimigo e sobrescreve mover() (polimorfismo).
 * Não aparece no nível fácil.
 */
public class InimigoSabotador extends Inimigo {

    public InimigoSabotador(Jogo jogo, int linha, int coluna) {
        super(jogo, linha, coluna, 600); // um passo a cada 0,6 s
    }

    /**
     * Regra do sabotador: se houver uma bomba numa célula vizinha (N, S, L ou O)
     * que ainda esteja na primeira metade da contagem (menos de 2,5 s), ele a
     * desarma e a transforma em uma armadilha camuflada, desenhada como caixote.
     * A armadilha explode na hora se o jogador encostar nela ou se o fogo a atingir.
     * Se não encontrar bomba, anda aleatoriamente.
     */
    @Override
    public void mover() {
        Tabuleiro tabuleiro = getJogo().getTabuleiro();
        for (int d = 0; d < 4; d++) {
            int linha = getLinha() + Tabuleiro.DIRECAO_LINHA[d];
            int coluna = getColuna() + Tabuleiro.DIRECAO_COLUNA[d];
            if (tabuleiro.dentro(linha, coluna)) {
                Bomba bomba = tabuleiro.getCelula(linha, coluna).getBomba();
                if (bomba != null && bomba.podeSerDesarmada()) {
                    bomba.virarArmadilha();
                    return; // gastou o passo desarmando a bomba
                }
            }
        }
        moverAleatorio();
    }

    @Override
    public String getTipo() {
        return "SABOTADOR";
    }
}
