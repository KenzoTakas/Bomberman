package br.ufpel.poo.bomberman.entidades;

import br.ufpel.poo.bomberman.modelo.Jogo;
import br.ufpel.poo.bomberman.modelo.Tabuleiro;
import java.util.ArrayList;
import java.util.Random;

/**
 * Classe abstrata para todos os inimigos. Herda de Personagem, implementa
 * IDestrutivel (o fogo mata o inimigo) e Runnable (cada inimigo anda na sua
 * própria Thread, em paralelo com o jogador).
 *
 * O método mover() é abstrato: cada tipo de inimigo (Comum, Rastreador,
 * Sabotador) sobrescreve mover() com o seu jeito de andar (polimorfismo).
 */
public abstract class Inimigo extends Personagem implements IDestrutivel, Runnable {

    private Jogo jogo;
    private int intervalo;           // tempo entre um passo e outro, em ms (define a velocidade)
    private volatile boolean ativo;  // quando fica false, a thread do inimigo termina
    private Random sorteio = new Random();

    public Inimigo(Jogo jogo, int linha, int coluna, int intervalo) {
        super(linha, coluna);
        this.jogo = jogo;
        this.intervalo = intervalo;
    }

    /** Dá um passo. Cada tipo de inimigo decide para onde ir. */
    public abstract void mover();

    /** Nome do tipo ("COMUM", "RASTREADOR" ou "SABOTADOR"), usado no desenho e no save. */
    public abstract String getTipo();

    /** Cria e inicia a thread do inimigo. */
    public void iniciar() {
        ativo = true;
        new Thread(this).start();
    }

    /** Encerra a thread do inimigo (pela flag, nunca com stop()). */
    public void parar() {
        ativo = false;
    }

    /**
     * Código executado pela thread do inimigo: dorme um pouco (Thread.sleep
     * controla a velocidade) e depois dá um passo.
     */
    @Override
    public void run() {
        while (ativo) {
            try {
                Thread.sleep(intervalo);
            } catch (InterruptedException e) {
                return;
            }
            // synchronized(jogo): enquanto este inimigo anda, nenhuma outra
            // thread (teclado, bombas, outros inimigos) mexe no tabuleiro
            synchronized (jogo) {
                if (ativo && isVivo() && !jogo.isPausado() && jogo.getEstado() == Jogo.JOGANDO) {
                    mover();
                    jogo.verificarContato();
                }
            }
        }
    }

    /** O fogo mata o inimigo e a thread dele termina. */
    @Override
    public void receberExplosao() {
        setVivo(false);
        ativo = false;
    }

    /** Pontos ganhos por eliminar um inimigo. */
    @Override
    public int getPontos() {
        return 100;
    }

    /**
     * Tenta andar uma célula na direção (deltaLinha, deltaColuna).
     * Só anda se a célula de destino estiver livre (sem parede, caixote ou bomba).
     */
    protected boolean tentarMover(int deltaLinha, int deltaColuna) {
        int novaLinha = getLinha() + deltaLinha;
        int novaColuna = getColuna() + deltaColuna;
        if (jogo.getTabuleiro().estaLivre(novaLinha, novaColuna)) {
            setLinha(novaLinha);
            setColuna(novaColuna);
            return true;
        }
        return false;
    }

    /** Sorteia uma das direções livres e anda para ela. */
    protected void moverAleatorio() {
        Tabuleiro tabuleiro = jogo.getTabuleiro();
        ArrayList<Integer> direcoesLivres = new ArrayList<Integer>();
        for (int d = 0; d < 4; d++) {
            int linha = getLinha() + Tabuleiro.DIRECAO_LINHA[d];
            int coluna = getColuna() + Tabuleiro.DIRECAO_COLUNA[d];
            if (tabuleiro.estaLivre(linha, coluna)) {
                direcoesLivres.add(d);
            }
        }
        if (!direcoesLivres.isEmpty()) {
            int d = direcoesLivres.get(sorteio.nextInt(direcoesLivres.size()));
            tentarMover(Tabuleiro.DIRECAO_LINHA[d], Tabuleiro.DIRECAO_COLUNA[d]);
        }
    }

    protected Jogo getJogo() {
        return jogo;
    }
}
