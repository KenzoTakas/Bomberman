package br.ufpel.poo.bomberman.entidades;

/**
 * O personagem principal, controlado pelo teclado. Herda de Personagem e
 * implementa IDestrutivel (o fogo das bombas também o atinge).
 * Atributos iniciais (pedidos no enunciado): 3 vidas, 1 bomba por vez e raio 1.
 */
public class Jogador extends Personagem implements IDestrutivel {

    public static final int VIDAS_INICIAIS = 3;

    private String nome;
    private int vidas;
    private int maxBombas; // quantas bombas pode ter plantadas ao mesmo tempo
    private int raio;      // até quantas células a explosão alcança

    public Jogador(String nome, int linha, int coluna) {
        super(linha, coluna);
        this.nome = nome;
        this.vidas = VIDAS_INICIAIS;
        this.maxBombas = 1;
        this.raio = 1;
    }

    /**
     * Coloca o jogador de volta no início da fase (usado quando a fase recomeça).
     * Mantém as vidas, mas o raio e as bombas voltam ao valor inicial,
     * porque os power-ups voltam a ficar escondidos no mapa.
     */
    public void voltarAoInicio(int linha, int coluna) {
        setLinha(linha);
        setColuna(coluna);
        setVivo(true);
        maxBombas = 1;
        raio = 1;
    }

    /** Perde uma vida (por fogo ou por encostar em um inimigo). */
    public void perderVida() {
        if (vidas > 0) {
            vidas--;
        }
        setVivo(false);
    }

    /** Para o jogador, ser atingido pelo fogo significa perder uma vida. */
    @Override
    public void receberExplosao() {
        perderVida();
    }

    /** Ninguém ganha pontos por atingir o próprio jogador. */
    @Override
    public int getPontos() {
        return 0;
    }

    public String getNome() {
        return nome;
    }

    public int getVidas() {
        return vidas;
    }

    public void setVidas(int vidas) {
        this.vidas = vidas;
    }

    public int getMaxBombas() {
        return maxBombas;
    }

    public void setMaxBombas(int maxBombas) {
        this.maxBombas = maxBombas;
    }

    public int getRaio() {
        return raio;
    }

    public void setRaio(int raio) {
        this.raio = raio;
    }
}
