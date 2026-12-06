package br.ufpel.poo.bomberman.modelo;

import br.ufpel.poo.bomberman.arquivos.LeitorMapa;
import br.ufpel.poo.bomberman.entidades.IDestrutivel;
import br.ufpel.poo.bomberman.entidades.Inimigo;
import br.ufpel.poo.bomberman.entidades.InimigoComum;
import br.ufpel.poo.bomberman.entidades.InimigoRastreador;
import br.ufpel.poo.bomberman.entidades.InimigoSabotador;
import br.ufpel.poo.bomberman.entidades.Jogador;
import br.ufpel.poo.bomberman.excecoes.ArquivoInvalidoException;
import br.ufpel.poo.bomberman.excecoes.LimiteDeBombasAtingidoException;
import br.ufpel.poo.bomberman.excecoes.MovimentoInvalidoException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

/**
 * Classe central com as regras do jogo (separada da interface gráfica).
 * Usa composição: o jogo "tem" um tabuleiro, um jogador, uma lista de inimigos
 * e uma lista de bombas.
 *
 * O mapa é montado assim: as paredes vêm do arquivo da dificuldade e o resto
 * é sorteado com um Random criado a partir da SEMENTE. Guardando a semente,
 * dá para recriar exatamente o mesmo mapa no "Reiniciar Jogo".
 *
 * Vários métodos são "synchronized": o teclado (thread da interface), os
 * inimigos e as bombas (cada um na sua thread) mexem no mesmo tabuleiro, e o
 * synchronized garante que só uma thread por vez entra nesses métodos.
 */
public class Jogo {

    // Estados possíveis da partida
    public static final int JOGANDO = 0;
    public static final int VITORIA = 1;
    public static final int DERROTA = 2;

    public static final int PONTOS_VITORIA = 500; // bônus por vencer
    public static final int DICAS_POR_JOGO = 3;
    private static final int ALCANCE_DICA = 2;    // a dica olha 2 células para cada lado
    private static final int POWERUPS_RAIO = 2;   // quantos power-ups de cada tipo por mapa
    private static final int POWERUPS_BOMBA = 2;
    private static final int DISTANCIA_MINIMA_INIMIGO = 5; // inimigos nascem longe do jogador

    private String dificuldade;  // "facil", "medio" ou "dificil"
    private long semente;        // semente do sorteio do mapa
    private char[][] layout;     // paredes lidas do arquivo
    private Tabuleiro tabuleiro;
    private Jogador jogador;
    private ArrayList<Inimigo> inimigos = new ArrayList<Inimigo>();
    private ArrayList<Bomba> bombas = new ArrayList<Bomba>();
    private int pontuacao = 0;
    private int dicasRestantes = DICAS_POR_JOGO;
    private volatile int estado = JOGANDO;
    private volatile boolean pausado = false;
    private volatile String mensagem = ""; // aviso mostrado embaixo do mapa

    /**
     * Cria uma partida nova. Lê o arquivo do mapa, então pode lançar exceção
     * se o arquivo não existir (IOException) ou estiver errado (ArquivoInvalidoException).
     */
    public Jogo(String nomeJogador, String dificuldade, long semente) throws IOException, ArquivoInvalidoException {
        this.dificuldade = dificuldade;
        this.semente = semente;
        this.layout = LeitorMapa.ler(dificuldade);
        this.jogador = new Jogador(nomeJogador, 0, 0);
        montarFase();
    }

    /**
     * Monta a fase do zero usando sempre a mesma semente:
     * mesma semente = mesmos caixotes e mesmas posições iniciais.
     * Os sorteios são sempre feitos na mesma ordem (caixotes, depois inimigos),
     * senão a mesma semente daria resultados diferentes.
     */
    private void montarFase() {
        Random sorteio = new Random(semente);
        tabuleiro = new Tabuleiro(layout);
        bombas = new ArrayList<Bomba>();
        inimigos = new ArrayList<Inimigo>();
        jogador.voltarAoInicio(tabuleiro.getLinhaInicial(), tabuleiro.getColunaInicial());

        // A quantidade de caixotes e de inimigos depende da dificuldade
        int caixotes;
        int comuns;
        int rastreadores;
        int sabotadores;
        if (dificuldade.equals("facil")) {
            caixotes = 35;
            comuns = 3;
            rastreadores = 1;
            sabotadores = 0; // o nível fácil não tem sabotador
        } else if (dificuldade.equals("medio")) {
            caixotes = 45;
            comuns = 3;
            rastreadores = 2;
            sabotadores = 1;
        } else {
            caixotes = 55;
            comuns = 3;
            rastreadores = 2;
            sabotadores = 2;
        }
        tabuleiro.sortearCaixotes(sorteio, caixotes, POWERUPS_RAIO, POWERUPS_BOMBA);

        // Inimigos em posições livres sorteadas, longe do jogador
        ArrayList<int[]> posicoes = tabuleiro.posicoesLivresLonge(DISTANCIA_MINIMA_INIMIGO);
        for (int i = 0; i < comuns && !posicoes.isEmpty(); i++) {
            int[] p = posicoes.remove(sorteio.nextInt(posicoes.size()));
            inimigos.add(new InimigoComum(this, p[0], p[1]));
        }
        for (int i = 0; i < rastreadores && !posicoes.isEmpty(); i++) {
            int[] p = posicoes.remove(sorteio.nextInt(posicoes.size()));
            inimigos.add(new InimigoRastreador(this, p[0], p[1]));
        }
        for (int i = 0; i < sabotadores && !posicoes.isEmpty(); i++) {
            int[] p = posicoes.remove(sorteio.nextInt(posicoes.size()));
            inimigos.add(new InimigoSabotador(this, p[0], p[1]));
        }
    }

    /**
     * Usado ao carregar um jogo salvo: troca a pontuação, as dicas e os
     * inimigos pelos valores que estavam no arquivo.
     */
    public synchronized void carregarEstado(int pontuacao, int dicasRestantes, ArrayList<Inimigo> inimigosSalvos) {
        this.pontuacao = pontuacao;
        this.dicasRestantes = dicasRestantes;
        this.inimigos = inimigosSalvos;
    }

    /** Começa as threads dos inimigos (chamado quando a partida aparece na tela). */
    public synchronized void iniciarThreads() {
        for (Inimigo inimigo : inimigos) {
            inimigo.iniciar();
        }
    }

    /**
     * Move o jogador uma célula na direção (deltaLinha, deltaColuna).
     * Só existem 4 direções: (-1,0) cima, (1,0) baixo, (0,-1) esquerda, (0,1) direita.
     * Lança MovimentoInvalidoException se o destino estiver fora do mapa ou bloqueado.
     */
    public synchronized void moverJogador(int deltaLinha, int deltaColuna) throws MovimentoInvalidoException {
        if (estado != JOGANDO || pausado) {
            return;
        }
        int novaLinha = jogador.getLinha() + deltaLinha;
        int novaColuna = jogador.getColuna() + deltaColuna;

        if (!tabuleiro.dentro(novaLinha, novaColuna)) {
            throw new MovimentoInvalidoException("Não dá para sair do mapa!");
        }
        Celula destino = tabuleiro.getCelula(novaLinha, novaColuna);
        // Armadilha camuflada: parece um caixote, mas explode na hora se o jogador encostar
        if (destino.getBomba() != null && destino.getBomba().isArmadilha()) {
            explodir(destino.getBomba());
            mensagem = "Era uma armadilha do sabotador! " + mensagem;
            return;
        }
        if (destino.temParede()) {
            throw new MovimentoInvalidoException("Tem uma parede no caminho!");
        }
        if (destino.temCaixote()) {
            throw new MovimentoInvalidoException("Tem um caixote no caminho!");
        }
        if (destino.getBomba() != null) {
            throw new MovimentoInvalidoException("Tem uma bomba no caminho!");
        }

        jogador.setLinha(novaLinha);
        jogador.setColuna(novaColuna);
        mensagem = "";

        // Pegou um power-up? Cada tipo aplica a sua melhoria (polimorfismo).
        if (destino.getPowerUp() != null) {
            destino.getPowerUp().aplicar(jogador);
            mensagem = "Power-up: " + destino.getPowerUp().getDescricao() + "!";
            destino.setPowerUp(null);
        }

        // Chegou na porta? Só vence se todos os inimigos já foram eliminados.
        if (destino.isPorta()) {
            if (contarInimigosVivos() == 0) {
                estado = VITORIA;
                pontuacao += PONTOS_VITORIA;
                encerrarThreads();
                mensagem = "Você encontrou a saída!";
            } else {
                mensagem = "A porta só abre depois que todos os inimigos forem eliminados!";
            }
        }

        verificarContato(); // andou para cima de um inimigo?
    }

    /**
     * Se algum inimigo vivo estiver na mesma célula do jogador, o jogador perde
     * uma vida e a fase recomeça. Chamado depois de cada passo do jogador e de
     * cada passo de um inimigo.
     */
    public synchronized void verificarContato() {
        if (estado != JOGANDO) {
            return;
        }
        for (Inimigo inimigo : inimigos) {
            if (inimigo.isVivo() && inimigo.estaEm(jogador.getLinha(), jogador.getColuna())) {
                jogador.perderVida();
                aposPerderVida();
                return;
            }
        }
    }

    /** Quantos inimigos ainda estão vivos. */
    public synchronized int contarInimigosVivos() {
        int vivos = 0;
        for (Inimigo inimigo : inimigos) {
            if (inimigo.isVivo()) {
                vivos++;
            }
        }
        return vivos;
    }

    /**
     * Planta uma bomba na posição do jogador.
     * Lança LimiteDeBombasAtingidoException se ele já tiver o máximo de bombas armadas.
     */
    public synchronized void plantarBomba() throws LimiteDeBombasAtingidoException {
        if (estado != JOGANDO || pausado) {
            return;
        }
        Celula celula = tabuleiro.getCelula(jogador.getLinha(), jogador.getColuna());
        if (celula.getBomba() != null) {
            return; // já existe uma bomba aqui
        }
        if (contarBombasArmadas() >= jogador.getMaxBombas()) {
            throw new LimiteDeBombasAtingidoException("Limite de " + jogador.getMaxBombas()
                    + " bomba(s) ao mesmo tempo atingido!");
        }
        Bomba bomba = new Bomba(this, jogador.getLinha(), jogador.getColuna(), jogador.getRaio());
        celula.setBomba(bomba);
        bombas.add(bomba);
        bomba.iniciar(); // começa a thread do cronômetro
    }

    /**
     * Quantas bombas do jogador ainda estão com o cronômetro correndo.
     * Armadilhas não contam, senão o jogador poderia ficar sem conseguir plantar.
     */
    public synchronized int contarBombasArmadas() {
        int armadas = 0;
        for (Bomba bomba : bombas) {
            if (!bomba.isArmadilha()) {
                armadas++;
            }
        }
        return armadas;
    }

    /**
     * Explode uma bomba. Chamado pela thread da bomba quando o tempo acaba.
     *
     * A explosão se propaga em cruz: a partir da bomba, o fogo anda em cada uma
     * das 4 direções (N, S, L, O) até "raio" células.
     *  - Parede: a chama para antes dela.
     *  - Caixote: o caixote é destruído e a chama para nele.
     *  - Outra bomba: ela explode também (reação em cadeia) e a chama para nela.
     * Para a reação em cadeia é usada uma fila de bombas, em vez de recursão.
     */
    public synchronized void explodir(Bomba primeiraBomba) {
        if (primeiraBomba.isExplodiu() || estado != JOGANDO) {
            return;
        }
        ArrayList<Bomba> fila = new ArrayList<Bomba>();                    // bombas que vão explodir
        ArrayList<IDestrutivel> atingidos = new ArrayList<IDestrutivel>(); // tudo que o fogo pegou
        primeiraBomba.marcarExplodiu();
        fila.add(primeiraBomba);

        while (!fila.isEmpty()) {
            Bomba bomba = fila.remove(0);
            tabuleiro.getCelula(bomba.getLinha(), bomba.getColuna()).setBomba(null);
            bombas.remove(bomba);

            atingirCelula(bomba.getLinha(), bomba.getColuna(), atingidos); // o centro da cruz
            for (int d = 0; d < 4; d++) {
                for (int passo = 1; passo <= bomba.getRaio(); passo++) {
                    int linha = bomba.getLinha() + Tabuleiro.DIRECAO_LINHA[d] * passo;
                    int coluna = bomba.getColuna() + Tabuleiro.DIRECAO_COLUNA[d] * passo;
                    if (!tabuleiro.dentro(linha, coluna)) {
                        break;
                    }
                    Celula celula = tabuleiro.getCelula(linha, coluna);
                    if (celula.temParede()) {
                        break; // parede indestrutível: a chama para aqui
                    }
                    atingirCelula(linha, coluna, atingidos);
                    if (celula.temCaixote()) {
                        break; // caixote: vai ser destruído e a chama para nele
                    }
                    Bomba outra = celula.getBomba();
                    if (outra != null) {
                        if (!outra.isExplodiu()) {
                            outra.marcarExplodiu();
                            fila.add(outra); // reação em cadeia
                        }
                        break;
                    }
                }
            }
        }

        // Aplica o dano em tudo que foi atingido. Aqui não importa se é caixote,
        // inimigo ou jogador: cada um reage do seu jeito (polimorfismo pela interface).
        for (IDestrutivel alvo : atingidos) {
            alvo.receberExplosao();
            pontuacao += alvo.getPontos();
        }
        tabuleiro.removerCaixotesDestruidos();
        removerInimigosMortos();
        if (!jogador.isVivo()) {
            aposPerderVida();
        }
    }

    /** Acende o fogo em uma célula e anota quem estava nela para receber o dano. */
    private void atingirCelula(int linha, int coluna, ArrayList<IDestrutivel> atingidos) {
        Celula celula = tabuleiro.getCelula(linha, coluna);
        celula.acenderFogo();
        // Só blocos que implementam IDestrutivel (o caixote) sofrem dano; a parede não.
        if (celula.getBloco() instanceof IDestrutivel) {
            adicionarSemRepetir(atingidos, (IDestrutivel) celula.getBloco());
        }
        for (Inimigo inimigo : inimigos) {
            if (inimigo.isVivo() && inimigo.estaEm(linha, coluna)) {
                adicionarSemRepetir(atingidos, inimigo);
            }
        }
        if (jogador.estaEm(linha, coluna)) {
            adicionarSemRepetir(atingidos, jogador);
        }
    }

    /** Tira da lista os inimigos que morreram (percorre de trás para frente para poder remover). */
    private void removerInimigosMortos() {
        for (int i = inimigos.size() - 1; i >= 0; i--) {
            if (!inimigos.get(i).isVivo()) {
                inimigos.remove(i);
            }
        }
    }

    /** Evita contar o mesmo objeto duas vezes quando duas chamas o atingem. */
    private void adicionarSemRepetir(ArrayList<IDestrutivel> lista, IDestrutivel alvo) {
        if (!lista.contains(alvo)) {
            lista.add(alvo);
        }
    }

    /**
     * Chamado depois que o jogador perde uma vida.
     * Se as vidas acabaram, é derrota. Senão, a fase recomeça do início
     * (mesma semente, então o mapa volta igual ao começo).
     */
    private void aposPerderVida() {
        encerrarThreads();
        if (jogador.getVidas() <= 0) {
            estado = DERROTA;
            mensagem = "Suas vidas acabaram!";
        } else {
            montarFase();
            iniciarThreads();
            mensagem = "Você perdeu uma vida! A fase recomeçou.";
        }
    }

    /**
     * Dica: diz se existe algum power-up escondido (embaixo de caixote) perto da
     * posição informada. "Perto" = até 2 células para cada lado (um quadrado 5x5).
     * Cada chamada gasta uma dica.
     */
    public synchronized boolean usarDica(int linha, int coluna) {
        if (dicasRestantes <= 0) {
            return false;
        }
        dicasRestantes--;
        for (int l = linha - ALCANCE_DICA; l <= linha + ALCANCE_DICA; l++) {
            for (int c = coluna - ALCANCE_DICA; c <= coluna + ALCANCE_DICA; c++) {
                if (tabuleiro.dentro(l, c)) {
                    Celula celula = tabuleiro.getCelula(l, c);
                    if (celula.temCaixote() && celula.getPowerUp() != null) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** Pausa: as threads continuam vivas, mas os inimigos não andam e as bombas não contam tempo. */
    public void pausar() {
        pausado = true;
    }

    public void continuar() {
        pausado = false;
    }

    public boolean isPausado() {
        return pausado;
    }

    /**
     * Encerra todas as threads do jogo (bombas e inimigos) mudando a flag
     * "ativo" de cada uma. Cada thread percebe a flag e termina o seu laço.
     */
    public synchronized void encerrarThreads() {
        for (Bomba bomba : bombas) {
            bomba.parar();
        }
        for (Inimigo inimigo : inimigos) {
            inimigo.parar();
        }
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public ArrayList<Inimigo> getInimigos() {
        return inimigos;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getDicasRestantes() {
        return dicasRestantes;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public long getSemente() {
        return semente;
    }

    public int getEstado() {
        return estado;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }
}
