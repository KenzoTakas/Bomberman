package br.ufpel.poo.bomberman.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Tela de boas-vindas, com os botões Jogar, Ranking e Sair. Herda de JPanel.
 * Cada botão só chama um método da JanelaPrincipal, que faz o trabalho.
 */
public class TelaBoasVindas extends JPanel {

    public TelaBoasVindas(JanelaPrincipal janela, boolean temJogoParaSalvar) {
        setLayout(new BorderLayout());
        setBackground(Estilo.FUNDO);
        setPreferredSize(new Dimension(500, 420));

        // Título
        JPanel topo = new JPanel(new GridLayout(0, 1, 0, 6));
        topo.setOpaque(false);
        topo.setBorder(BorderFactory.createEmptyBorder(50, 10, 10, 10));
        JLabel titulo = Estilo.criarTexto("BOMBERMAN", Estilo.FONTE_TITULO, Estilo.DESTAQUE);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel subtitulo = Estilo.criarTexto("Bem-vindo! Escolha uma opção", Estilo.FONTE_NORMAL, Estilo.TEXTO_SECUNDARIO);
        subtitulo.setHorizontalAlignment(SwingConstants.CENTER);
        topo.add(titulo);
        topo.add(subtitulo);
        add(topo, BorderLayout.NORTH);

        // Botões
        JPanel botoes = new JPanel(new GridLayout(0, 1, 0, 12));
        botoes.setOpaque(false);
        botoes.setBorder(BorderFactory.createEmptyBorder(30, 140, 50, 140));
        JButton botaoJogar = Estilo.criarBotao("Jogar");
        JButton botaoRanking = Estilo.criarBotao("Ranking");
        JButton botaoSair = Estilo.criarBotao("Sair");
        botaoJogar.addActionListener(e -> janela.mostrarNovoJogo());
        botaoRanking.addActionListener(e -> janela.mostrarRanking());
        botaoSair.addActionListener(e -> janela.sair());
        botoes.add(botaoJogar);
        botoes.add(botaoRanking);
        botoes.add(botaoSair);
        add(botoes, BorderLayout.CENTER);

        // O aviso fica sempre no rodapé (vazio quando não há partida guardada),
        // assim o espaço é o mesmo e os botões não mudam de tamanho.
        String textoAviso = " ";
        if (temJogoParaSalvar) {
            textoAviso = "Há uma partida em andamento: use Sair para salvá-la.";
        }
        JLabel aviso = Estilo.criarTexto(textoAviso, Estilo.FONTE_NORMAL, Estilo.DESTAQUE);
        aviso.setHorizontalAlignment(SwingConstants.CENTER);
        aviso.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(aviso, BorderLayout.SOUTH);
    }
}
