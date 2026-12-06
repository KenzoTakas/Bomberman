package br.ufpel.poo.bomberman.excecoes;

/**
 * Exceção personalizada lançada quando o jogador tenta plantar mais bombas
 * do que a sua capacidade permite (começa com 1 bomba simultânea).
 * Herda de Exception, então quem chama é obrigado a tratar com try/catch.
 */
public class LimiteDeBombasAtingidoException extends Exception {

    public LimiteDeBombasAtingidoException(String mensagem) {
        super(mensagem);
    }
}
