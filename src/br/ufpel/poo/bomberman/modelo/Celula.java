package br.ufpel.poo.bomberman.modelo;

import br.ufpel.poo.bomberman.entidades.Bloco;
import br.ufpel.poo.bomberman.entidades.Caixote;
import br.ufpel.poo.bomberman.entidades.Parede;
import br.ufpel.poo.bomberman.entidades.PowerUp;
import br.ufpel.poo.bomberman.entidades.PowerUpBomba;
import br.ufpel.poo.bomberman.entidades.PowerUpRaio;
import br.ufpel.poo.bomberman.excecoes.ArquivoInvalidoException;

/**
 * Uma posição (quadradinho) do labirinto.
 * Usa composição: a célula "tem um" bloco (parede, caixote ou nenhum), pode ter
 * um power-up, a porta de saída e uma bomba. Se houver um caixote, o power-up
 * e a porta ficam escondidos embaixo dele.
 * Os atributos são privados e acessados por getters/setters (encapsulamento).
 */
public class Celula {

    private Bloco bloco; // Parede, Caixote ou null (chão livre)
    private PowerUp powerUp; // power-up desta célula (escondido se houver caixote)
    private boolean porta;   // true se a porta de saída está nesta célula
    private Bomba bomba;     // bomba plantada nesta célula (ou null)
    private long fogoAte; // até que horário (em ms) o fogo aparece desenhado aqui

    private static final int DURACAO_FOGO = 500; // o fogo fica meio segundo na tela

    public Bloco getBloco() {
        return bloco;
    }

    public void setBloco(Bloco bloco) {
        this.bloco = bloco;
    }

    public PowerUp getPowerUp() {
        return powerUp;
    }

    public void setPowerUp(PowerUp powerUp) {
        this.powerUp = powerUp;
    }

    public boolean isPorta() {
        return porta;
    }

    public void setPorta(boolean porta) {
        this.porta = porta;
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

    /*
     * Símbolos usados no arquivo save.txt (as bombas não são salvas):
     *   '#' parede              '.' chão livre          'C' caixote vazio
     *   'R' caixote escondendo power-up de raio         'r' power-up de raio no chão
     *   'B' caixote escondendo power-up de bomba        'b' power-up de bomba no chão
     *   'S' caixote escondendo a porta de saída         's' porta de saída no chão
     */

    /** Devolve o símbolo desta célula para gravar no save. */
    public char getSimboloSave() {
        if (temCaixote()) {
            if (porta) {
                return 'S';
            }
            if (powerUp != null) {
                return powerUp.getSimbolo(); // 'R' ou 'B' (cada PowerUp sabe o seu)
            }
            return bloco.getSimbolo(); // 'C'
        }
        if (bloco != null) {
            return bloco.getSimbolo(); // '#'
        }
        if (porta) {
            return 's';
        }
        if (powerUp != null) {
            return Character.toLowerCase(powerUp.getSimbolo()); // 'r' ou 'b'
        }
        return '.';
    }

    /** Preenche esta célula a partir de um símbolo lido do save. */
    public void carregarSimbolo(char simbolo) throws ArquivoInvalidoException {
        bloco = null;
        powerUp = null;
        porta = false;
        bomba = null;
        if (simbolo == '#') {
            bloco = new Parede();
        } else if (simbolo == '.') {
            // chão livre: não tem nada
        } else if (simbolo == 'C') {
            bloco = new Caixote();
        } else if (simbolo == 'R') {
            bloco = new Caixote();
            powerUp = new PowerUpRaio();
        } else if (simbolo == 'B') {
            bloco = new Caixote();
            powerUp = new PowerUpBomba();
        } else if (simbolo == 'S') {
            bloco = new Caixote();
            porta = true;
        } else if (simbolo == 'r') {
            powerUp = new PowerUpRaio();
        } else if (simbolo == 'b') {
            powerUp = new PowerUpBomba();
        } else if (simbolo == 's') {
            porta = true;
        } else {
            throw new ArquivoInvalidoException("Caractere inválido '" + simbolo + "' no mapa do save.");
        }
    }
}
