package br.ufpel.poo.bomberman.gui;

import br.ufpel.poo.bomberman.arquivos.Ranking;
import br.ufpel.poo.bomberman.entidades.Jogador;
import br.ufpel.poo.bomberman.excecoes.LimiteDeBombasAtingidoException;
import br.ufpel.poo.bomberman.excecoes.MovimentoInvalidoException;
import br.ufpel.poo.bomberman.modelo.Jogo;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Tela onde a partida acontece: mostra o mapa, os atributos do jogador e os
 * botões (Pausar/Continuar, Dica, DEBUG e Sair).
 * Implementa Runnable: tem uma thread própria que redesenha a tela várias
 * vezes por segundo (o mesmo esquema da corrida de cavalos vista em aula).
 */
public class TelaJogo extends JPanel implements Runnable {

    private JanelaPrincipal janela;
    private Jogo jogo;
    private PainelMapa painelMapa;
    private volatile boolean ativo; // quando fica false, a thread de atualização termina
    private volatile boolean atualizacaoPendente = false; // já existe uma atualização na fila?

    // Textos com os atributos do jogador
    private JLabel labelVidas = Estilo.criarTexto("", Estilo.FONTE_NORMAL, Estilo.TEXTO);
    private JLabel labelBombas = Estilo.criarTexto("", Estilo.FONTE_NORMAL, Estilo.TEXTO);
    private JLabel labelRaio = Estilo.criarTexto("", Estilo.FONTE_NORMAL, Estilo.TEXTO);
    private JLabel labelPontuacao = Estilo.criarTexto("", Estilo.FONTE_NORMAL, Estilo.TEXTO);
    private JLabel labelDicas = Estilo.criarTexto("", Estilo.FONTE_NORMAL, Estilo.TEXTO);
    private JLabel labelInimigos = Estilo.criarTexto("", Estilo.FONTE_NORMAL, Estilo.TEXTO);
    private JLabel labelMensagem = Estilo.criarTexto(" ", Estilo.FONTE_NORMAL, Estilo.TEXTO_SECUNDARIO);

    private JButton botaoPausar = Estilo.criarBotao("Pausar");
    private JButton botaoDica = Estilo.criarBotao("Dica");
    private JButton botaoDebug = Estilo.criarBotao("DEBUG");
    private JButton botaoSair = Estilo.criarBotao("Sair");

    public TelaJogo(JanelaPrincipal janela, Jogo jogo) {
        this.janela = janela;
        this.jogo = jogo;
        setLayout(new BorderLayout());
        setBackground(Estilo.FUNDO);

        painelMapa = new PainelMapa(jogo);
        add(painelMapa, BorderLayout.CENTER);
        add(criarPainelLateral(), BorderLayout.EAST);

        // Barra de mensagens embaixo do mapa
        labelMensagem.setOpaque(true);
        labelMensagem.setBackground(Estilo.FUNDO_CLARO);
        labelMensagem.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        add(labelMensagem, BorderLayout.SOUTH);

        // Botões: cada um chama um método desta tela (lambdas de uma linha)
        botaoPausar.addActionListener(e -> pausarOuContinuar());
        botaoDica.addActionListener(e -> pedirDica());
        botaoDebug.addActionListener(e -> alternarDebug());
        botaoSair.addActionListener(e -> sair());

        // Teclado: classe anônima que herda de KeyAdapter e sobrescreve keyPressed
        painelMapa.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                tratarTecla(e.getKeyCode());
            }
        });
        atualizarTela();
    }

    /** Monta o painel da direita: atributos em cima e botões embaixo. */
    private JPanel criarPainelLateral() {
        JPanel atributos = new JPanel(new GridLayout(0, 1, 0, 6));
        atributos.setOpaque(false);
        atributos.add(Estilo.criarTexto(jogo.getJogador().getNome(), Estilo.FONTE_SUBTITULO, Estilo.DESTAQUE));
        atributos.add(Estilo.criarTexto("Nível " + nomeDaDificuldade(jogo.getDificuldade()),
                Estilo.FONTE_NORMAL, Estilo.TEXTO_SECUNDARIO));
        atributos.add(new JLabel(" ")); // espaço vazio entre o nome e os atributos
        atributos.add(labelVidas);
        atributos.add(labelBombas);
        atributos.add(labelRaio);
        atributos.add(labelPontuacao);
        atributos.add(labelDicas);
        atributos.add(labelInimigos);

        JPanel botoes = new JPanel(new GridLayout(0, 1, 0, 8));
        botoes.setOpaque(false);
        JButton[] todos = {botaoPausar, botaoDica, botaoDebug, botaoSair};
        for (JButton botao : todos) {
            // Os botões não "roubam" o foco: as teclas continuam indo para o mapa
            botao.setFocusable(false);
            botoes.add(botao);
        }

        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setBackground(Estilo.FUNDO);
        lateral.setPreferredSize(new Dimension(200, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        lateral.add(atributos, BorderLayout.NORTH);
        lateral.add(botoes, BorderLayout.SOUTH);
        return lateral;
    }

    /** Nome da dificuldade com acento, para mostrar na tela. */
    public static String nomeDaDificuldade(String dificuldade) {
        if (dificuldade.equals("facil")) {
            return "Fácil";
        } else if (dificuldade.equals("medio")) {
            return "Médio";
        }
        return "Difícil";
    }

    /**
     * Setas ou WASD movem o jogador e a barra de espaço planta uma bomba.
     * As exceções do jogo são tratadas aqui: a mensagem aparece embaixo do mapa.
     */
    private void tratarTecla(int codigo) {
        if (jogo.isPausado()) {
            jogo.setMensagem("O jogo está pausado. Clique em Continuar.");
            atualizarTela();
            return;
        }
        try {
            if (codigo == KeyEvent.VK_UP || codigo == KeyEvent.VK_W) {
                jogo.moverJogador(-1, 0);
            } else if (codigo == KeyEvent.VK_DOWN || codigo == KeyEvent.VK_S) {
                jogo.moverJogador(1, 0);
            } else if (codigo == KeyEvent.VK_LEFT || codigo == KeyEvent.VK_A) {
                jogo.moverJogador(0, -1);
            } else if (codigo == KeyEvent.VK_RIGHT || codigo == KeyEvent.VK_D) {
                jogo.moverJogador(0, 1);
            } else if (codigo == KeyEvent.VK_SPACE) {
                jogo.plantarBomba();
            }
        } catch (MovimentoInvalidoException e) {
            jogo.setMensagem(e.getMessage());
        } catch (LimiteDeBombasAtingidoException e) {
            jogo.setMensagem(e.getMessage());
        }
        atualizarTela();
    }

    /** Pausar/Continuar: para os inimigos e o relógio das bombas. */
    private void pausarOuContinuar() {
        if (jogo.isPausado()) {
            jogo.continuar();
        } else {
            jogo.pausar();
        }
        devolverFoco();
    }

    /**
     * Dica: o jogador digita uma posição e o jogo diz se há power-up escondido perto.
     * Enquanto a janela da dica está aberta, o jogo fica pausado.
     */
    private void pedirDica() {
        if (jogo.getDicasRestantes() <= 0) {
            JOptionPane.showMessageDialog(this, "Você não tem mais dicas nesta partida.");
            devolverFoco();
            return;
        }
        boolean estavaPausado = jogo.isPausado();
        jogo.pausar();
        String texto = JOptionPane.showInputDialog(this,
                "Digite a posição (linha e coluna), por exemplo: 5 7\n"
                + "Os números das linhas e colunas aparecem na borda do mapa.",
                "Dica (" + jogo.getDicasRestantes() + " restantes)", JOptionPane.QUESTION_MESSAGE);
        if (texto != null) { // null = o jogador clicou em Cancelar
            try {
                // aceita "5 7" ou "5,7"; split("\\s+") separa por um ou mais espaços
                String[] partes = texto.replace(",", " ").trim().split("\\s+");
                if (partes.length != 2) {
                    throw new NumberFormatException();
                }
                int linha = Integer.parseInt(partes[0]);
                int coluna = Integer.parseInt(partes[1]);
                if (!jogo.getTabuleiro().dentro(linha, coluna)) {
                    JOptionPane.showMessageDialog(this, "Essa posição está fora do mapa. A dica não foi gasta.");
                } else if (jogo.usarDica(linha, coluna)) {
                    JOptionPane.showMessageDialog(this, "Sim! Existe power-up escondido perto de ("
                            + linha + ", " + coluna + ").");
                } else {
                    JOptionPane.showMessageDialog(this, "Não há power-up escondido perto de ("
                            + linha + ", " + coluna + ").");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Posição inválida. Digite dois números, por exemplo: 5 7");
            }
        }
        if (!estavaPausado) {
            jogo.continuar();
        }
        devolverFoco();
    }

    /** DEBUG: mostra (ou esconde) o que está embaixo dos caixotes. */
    private void alternarDebug() {
        painelMapa.setDebug(!painelMapa.isDebug());
        botaoDebug.setText(painelMapa.isDebug() ? "DEBUG (ligado)" : "DEBUG");
        devolverFoco();
    }

    /**
     * Sair: pausa o jogo e oferece "Reiniciar Jogo" (mesmo mapa) ou "Novo Jogo"
     * (volta para a tela inicial). Se a janela for fechada no X, o jogo continua.
     */
    private void sair() {
        if (jogo.getEstado() != Jogo.JOGANDO) {
            return; // a partida já acabou: a tela de fim de jogo vai aparecer
        }
        boolean estavaPausado = jogo.isPausado();
        jogo.pausar();
        String[] opcoes = {"Reiniciar Jogo", "Novo Jogo"};
        int escolha = JOptionPane.showOptionDialog(this,
                "Encerrar esta partida?\n"
                + "Reiniciar Jogo: começa de novo com o mesmo mapa.\n"
                + "Novo Jogo: volta para a tela inicial.",
                "Sair", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
        if (escolha == 0) {
            encerrar();
            janela.reiniciarJogo(jogo);
        } else if (escolha == 1) {
            encerrar();
            janela.voltarParaInicio(jogo);
        } else {
            if (!estavaPausado) {
                jogo.continuar();
            }
            devolverFoco();
        }
    }

    /** Encerra a thread desta tela e as threads do jogo (inimigos e bombas). */
    private void encerrar() {
        parar();
        jogo.encerrarThreads();
    }

    /**
     * Fim de jogo: grava a pontuação no ranking, mostra se o jogador ganhou ou
     * perdeu e oferece "Reiniciar Jogo" (mesma dificuldade e mapa) ou "Novo Jogo".
     */
    private void mostrarFimDeJogo() {
        atualizarTela();
        String nome = jogo.getJogador().getNome();
        try {
            Ranking.adicionar(nome, jogo.getPontuacao());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Não foi possível gravar o ranking:\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
        String texto;
        String titulo;
        if (jogo.getEstado() == Jogo.VITORIA) {
            titulo = "Vitória!";
            texto = "Parabéns, " + nome + "! Você VENCEU!";
        } else {
            titulo = "Derrota";
            texto = "Que pena, " + nome + "! Você PERDEU.";
        }
        texto += "\nPontuação final: " + jogo.getPontuacao();

        String[] opcoes = {"Reiniciar Jogo", "Novo Jogo"};
        int escolha = JOptionPane.showOptionDialog(this, texto, titulo, JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE, null, opcoes, opcoes[0]);
        if (escolha == 0) {
            janela.reiniciarJogo(jogo);
        } else {
            janela.voltarParaInicio(null); // fechar no X também volta para o início
        }
    }

    /** Depois de clicar em um botão, as teclas voltam para o mapa. */
    private void devolverFoco() {
        painelMapa.requestFocusInWindow();
        atualizarTela();
    }

    /** Começa a thread que atualiza a tela. */
    public void iniciar() {
        ativo = true;
        new Thread(this).start();
        painelMapa.requestFocusInWindow();
    }

    /** Para a thread de atualização (usando a flag, nunca stop()). */
    public void parar() {
        ativo = false;
    }

    @Override
    public void run() {
        while (ativo) {
            try {
                Thread.sleep(50); // cerca de 20 atualizações por segundo
            } catch (InterruptedException e) {
                return;
            }
            // Mudanças na tela devem ser feitas na thread da interface (invokeLater).
            // Só pede uma nova atualização quando a anterior já terminou, para a fila
            // da interface não encher e as teclas não ficarem atrasadas.
            if (!atualizacaoPendente) {
                atualizacaoPendente = true;
                SwingUtilities.invokeLater(() -> atualizarTela());
            }

            // A partida acabou (vitória ou derrota): para de atualizar e mostra o resultado
            if (ativo && jogo.getEstado() != Jogo.JOGANDO) {
                ativo = false;
                SwingUtilities.invokeLater(() -> mostrarFimDeJogo());
            }
        }
    }

    /** Atualiza os textos dos atributos e redesenha o mapa. */
    private void atualizarTela() {
        atualizacaoPendente = false;
        synchronized (jogo) {
            Jogador jogador = jogo.getJogador();
            labelVidas.setText("Vidas: " + jogador.getVidas());
            labelBombas.setText("Bombas: " + jogo.contarBombasArmadas() + " / " + jogador.getMaxBombas());
            labelRaio.setText("Raio: " + jogador.getRaio());
            labelPontuacao.setText("Pontuação: " + jogo.getPontuacao());
            labelDicas.setText("Dicas: " + jogo.getDicasRestantes());
            labelInimigos.setText("Inimigos: " + jogo.contarInimigosVivos());
            String mensagem = jogo.getMensagem();
            labelMensagem.setText(mensagem.isEmpty() ? " " : mensagem);
            botaoPausar.setText(jogo.isPausado() ? "Continuar" : "Pausar");
        }
        painelMapa.repaint();
    }
}
