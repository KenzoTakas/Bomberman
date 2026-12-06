package br.ufpel.poo.bomberman.gui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Tela que aparece depois de clicar em "Jogar": o jogador carrega um jogo
 * salvo ou digita o nome (usado no ranking) e escolhe a dificuldade.
 * Herda de JPanel.
 */
public class TelaNovoJogo extends JPanel {

    private JanelaPrincipal janela;
    private JTextField campoNome = new JTextField(15);

    public TelaNovoJogo(JanelaPrincipal janela) {
        this.janela = janela;
        setLayout(new GridLayout(0, 1, 0, 10));
        setBackground(Estilo.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(24, 50, 24, 50));
        setPreferredSize(new Dimension(500, 420));

        JLabel titulo = Estilo.criarTexto("Novo Jogo", Estilo.FONTE_SUBTITULO, Estilo.DESTAQUE);
        titulo.setFont(titulo.getFont().deriveFont(26f));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        add(titulo);

        // Campo do nome
        JPanel linhaNome = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        linhaNome.setOpaque(false);
        linhaNome.add(Estilo.criarTexto("Seu nome:", Estilo.FONTE_NORMAL, Estilo.TEXTO));
        campoNome.setFont(Estilo.FONTE_NORMAL);
        campoNome.setForeground(Estilo.TEXTO);
        campoNome.setBackground(Estilo.FUNDO_CLARO);
        campoNome.setCaretColor(Estilo.TEXTO);
        campoNome.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        linhaNome.add(campoNome);
        add(linhaNome);

        JLabel textoDificuldade = Estilo.criarTexto("Escolha a dificuldade", Estilo.FONTE_NORMAL, Estilo.TEXTO_SECUNDARIO);
        textoDificuldade.setHorizontalAlignment(SwingConstants.CENTER);
        add(textoDificuldade);

        JPanel linhaDificuldade = new JPanel(new GridLayout(1, 3, 10, 0));
        linhaDificuldade.setOpaque(false);
        JButton botaoFacil = Estilo.criarBotao("Fácil");
        JButton botaoMedio = Estilo.criarBotao("Médio");
        JButton botaoDificil = Estilo.criarBotao("Difícil");
        botaoFacil.addActionListener(e -> iniciar("facil"));
        botaoMedio.addActionListener(e -> iniciar("medio"));
        botaoDificil.addActionListener(e -> iniciar("dificil"));
        linhaDificuldade.add(botaoFacil);
        linhaDificuldade.add(botaoMedio);
        linhaDificuldade.add(botaoDificil);
        add(linhaDificuldade);

        JLabel explicacao = Estilo.criarTexto("O nível Fácil não tem o inimigo sabotador.",
                Estilo.FONTE_NORMAL, Estilo.TEXTO_SECUNDARIO);
        explicacao.setFont(explicacao.getFont().deriveFont(12f));
        explicacao.setHorizontalAlignment(SwingConstants.CENTER);
        add(explicacao);

        JButton botaoCarregar = Estilo.criarBotao("Carregar jogo salvo");
        botaoCarregar.addActionListener(e -> janela.carregarJogoSalvo());
        add(botaoCarregar);

        JButton botaoVoltar = Estilo.criarBotao("Voltar");
        botaoVoltar.addActionListener(e -> janela.mostrarBoasVindas());
        add(botaoVoltar);
    }

    /** Confere se o nome foi digitado e começa a partida na dificuldade escolhida. */
    private void iniciar(String dificuldade) {
        String nome = campoNome.getText().trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite o seu nome para o ranking.");
            campoNome.requestFocusInWindow();
            return;
        }
        janela.comecarJogo(nome, dificuldade);
    }
}
