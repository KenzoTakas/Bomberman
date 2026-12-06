package br.ufpel.poo.bomberman.excecoes;

/**
 * Exceção personalizada lançada quando o jogador tenta andar para uma posição
 * proibida: parede, caixote, bomba ou fora do mapa.
 * Herda de Exception, então quem chama é obrigado a tratar com try/catch.
 */
public class MovimentoInvalidoException extends Exception {

    public MovimentoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
