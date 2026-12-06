package br.ufpel.poo.bomberman.gui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;

/**
 * Cores, fontes e componentes padronizados usados por todas as telas.
 * Deixar isso num lugar só mantém o visual igual em todo o jogo.
 * Só tem constantes e métodos estáticos (não precisa criar objetos desta classe).
 */
public class Estilo {

    // Cores da interface
    public static final Color FUNDO = new Color(34, 40, 49);
    public static final Color FUNDO_CLARO = new Color(48, 55, 66);
    public static final Color TEXTO = new Color(236, 239, 244);
    public static final Color TEXTO_SECUNDARIO = new Color(150, 160, 175);
    public static final Color DESTAQUE = new Color(255, 196, 0);

    // Fontes
    public static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 40);
    public static final Font FONTE_SUBTITULO = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONTE_NORMAL = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONTE_NEGRITO = new Font("SansSerif", Font.BOLD, 14);

    /** Cria um botão "chapado" (sem degradê), com as cores do jogo. */
    public static JButton criarBotao(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(FONTE_NEGRITO);
        botao.setForeground(TEXTO);
        botao.setBackground(FUNDO_CLARO);
        botao.setFocusPainted(false);
        botao.setContentAreaFilled(false);
        botao.setOpaque(true);
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 80, 95)),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        return botao;
    }

    /** Cria um texto com a fonte e a cor pedidas. */
    public static JLabel criarTexto(String texto, Font fonte, Color cor) {
        JLabel label = new JLabel(texto);
        label.setFont(fonte);
        label.setForeground(cor);
        return label;
    }
}
