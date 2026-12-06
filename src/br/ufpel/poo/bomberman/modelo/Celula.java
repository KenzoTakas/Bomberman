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

    public Bloco getBloco() {
        return bloco;
    }

    public void setBloco(Bloco bloco) {
        this.bloco = bloco;
    }

    public boolean temParede() {
        return bloco instanceof Parede;
    }

    public boolean temCaixote() {
        return bloco instanceof Caixote;
    }

    /** Diz se um personagem pode entrar nesta célula. */
    public boolean estaLivre() {
        return bloco == null;
    }
}
