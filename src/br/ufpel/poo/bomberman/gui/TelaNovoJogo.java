package br.ufpel.poo.bomberman.gui;

import java.awt.Dimension;
import java.awt.Font;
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
        setLayout(new GridLayout(0, 1, 8, 8));
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        setPreferredSize(new Dimension(500, 400));

        JLabel titulo = new JLabel("Novo Jogo", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        add(titulo);

        JPanel linhaNome = new JPanel();
        linhaNome.add(new JLabel("Seu nome (para o ranking):"));
        linhaNome.add(campoNome);
        add(linhaNome);

        add(new JLabel("Escolha a dificuldade:", SwingConstants.CENTER));
        JPanel linhaDificuldade = new JPanel(new GridLayout(1, 3, 8, 0));
        JButton botaoFacil = new JButton("Fácil");
        JButton botaoMedio = new JButton("Médio");
        JButton botaoDificil = new JButton("Difícil");
        botaoFacil.addActionListener(e -> iniciar("facil"));
        botaoMedio.addActionListener(e -> iniciar("medio"));
        botaoDificil.addActionListener(e -> iniciar("dificil"));
        linhaDificuldade.add(botaoFacil);
        linhaDificuldade.add(botaoMedio);
        linhaDificuldade.add(botaoDificil);
        add(linhaDificuldade);

        JLabel explicacao = new JLabel("O nível Fácil não tem o inimigo sabotador.",
                SwingConstants.CENTER);
        explicacao.setFont(explicacao.getFont().deriveFont(11f));
        add(explicacao);

        JButton botaoCarregar = new JButton("Carregar jogo salvo");
        botaoCarregar.addActionListener(e -> janela.carregarJogoSalvo());
        add(botaoCarregar);

        JButton botaoVoltar = new JButton("Voltar");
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
