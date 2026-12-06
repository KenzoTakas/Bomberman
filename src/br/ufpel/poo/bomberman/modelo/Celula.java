package br.ufpel.poo.bomberman.modelo;

import br.ufpel.poo.bomberman.entidades.Bloco;
import br.ufpel.poo.bomberman.entidades.Caixote;
import br.ufpel.poo.bomberman.entidades.Parede;

/**
 * Uma posição (quadradinho) do labirinto.
 * Usa composição: a célula "tem um" bloco (parede, caixote ou nenhum).
 * Os atributos são privados e acessados por getters/setters (encapsulamento).
 */
public class Celula {

    private Bloco bloco; // Parede, Caixote ou null (chão livre)
    private Bomba bomba; // bomba plantada nesta célula (ou null)
    private long fogoAte; // até que horário (em ms) o fogo aparece desenhado aqui

    private static final int DURACAO_FOGO = 500; // o fogo fica meio segundo na tela

    public Bloco getBloco() {
        return bloco;
    }

    public void setBloco(Bloco bloco) {
        this.bloco = bloco;
    }

    public Bomba getBomba() {
        return bomba;
    }

    public void setBomba(Bomba bomba) {
        this.bomba = bomba;
    }

    public boolean temParede() {
        return bloco instanceof Parede;
    }

    public boolean temCaixote() {
        return bloco instanceof Caixote;
    }

    /** Acende o fogo nesta célula por meio segundo (é só o efeito visual da explosão). */
    public void acenderFogo() {
        fogoAte = System.currentTimeMillis() + DURACAO_FOGO;
    }

    public boolean temFogo() {
        return System.currentTimeMillis() < fogoAte;
    }

    /** Se o caixote desta célula foi destruído pelo fogo, tira ele daqui. */
    public void removerCaixoteDestruido() {
        if (temCaixote() && ((Caixote) bloco).isDestruido()) {
            bloco = null;
        }
    }

    /** Diz se um personagem pode entrar nesta célula (não tem bloco nem bomba). */
    public boolean estaLivre() {
        return bloco == null && bomba == null;
    }
}
