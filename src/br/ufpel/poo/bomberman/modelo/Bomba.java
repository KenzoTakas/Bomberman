package br.ufpel.poo.bomberman.modelo;

/**
 * Bomba-relógio plantada pelo jogador. Implementa Runnable: cada bomba tem a
 * sua própria Thread, que funciona como o cronômetro do fusível.
 * A bomba explode 5 segundos depois de plantada.
 *
 * Se um inimigo sabotador a desarmar, ela vira uma ARMADILHA: o cronômetro
 * para (a thread termina), ela passa a ser desenhada como um caixote e só
 * explode se o jogador encostar nela ou se o fogo de outra bomba a atingir.
 */
public class Bomba implements Runnable {

    public static final int TEMPO_DETONACAO = 5000; // 5 segundos, em milissegundos
    public static final int METADE_DO_TEMPO = 2500; // até aqui o sabotador consegue desarmar
    private static final int PASSO = 100;           // o cronômetro anda de 100 em 100 ms

    private Jogo jogo;
    private int linha;
    private int coluna;
    private int raio;               // alcance da explosão (copiado do jogador ao plantar)
    private int tempoDecorrido = 0; // em milissegundos
    // volatile: estes valores são lidos por mais de uma thread
    private volatile boolean ativo;
    private volatile boolean explodiu;
    private volatile boolean armadilha;

    public Bomba(Jogo jogo, int linha, int coluna, int raio) {
        this.jogo = jogo;
        this.linha = linha;
        this.coluna = coluna;
        this.raio = raio;
    }

    /** Cria e inicia a thread do cronômetro. */
    public void iniciar() {
        ativo = true;
        new Thread(this).start();
    }

    /** Encerra a thread do cronômetro (pela flag, nunca com stop()). */
    public void parar() {
        ativo = false;
    }

    /**
     * Código executado pela thread da bomba.
     * A cada 100 ms soma o tempo (se o jogo não estiver pausado). Quando chega
     * a 5 segundos, pede ao jogo para explodir a bomba.
     */
    @Override
    public void run() {
        while (ativo && !explodiu && !armadilha) {
            try {
                Thread.sleep(PASSO);
            } catch (InterruptedException e) {
                return;
            }
            // synchronized(jogo): enquanto o cronômetro atualiza e a bomba explode,
            // nenhuma outra thread mexe no tabuleiro
            synchronized (jogo) {
                // confere de novo: enquanto a thread dormia, o jogo pode ter sido encerrado
                if (ativo && !explodiu && !armadilha && !jogo.isPausado()) {
                    tempoDecorrido += PASSO;
                    if (tempoDecorrido >= TEMPO_DETONACAO) {
                        jogo.explodir(this);
                    }
                }
            }
        }
    }

    /** Segundos que faltam para explodir (para mostrar na tela). */
    public int getSegundosRestantes() {
        return (TEMPO_DETONACAO - tempoDecorrido + 999) / 1000;
    }

    /** O sabotador só consegue desarmar a bomba na primeira metade da contagem. */
    public boolean podeSerDesarmada() {
        return !armadilha && !explodiu && tempoDecorrido < METADE_DO_TEMPO;
    }

    /** Transforma a bomba em armadilha camuflada (o cronômetro para). */
    public void virarArmadilha() {
        armadilha = true;
    }

    public boolean isArmadilha() {
        return armadilha;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }

    public int getRaio() {
        return raio;
    }

    public boolean isExplodiu() {
        return explodiu;
    }

    public void marcarExplodiu() {
        explodiu = true;
    }
}
